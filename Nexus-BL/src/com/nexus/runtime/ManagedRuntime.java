package com.nexus.runtime;

import java.util.*;
import java.util.concurrent.*;
import org.mozilla.javascript.*;
import org.mozilla.javascript.json.JsonParser;

/**
 * Opt-in managed scripting for trusted mods. Dedicated thread guarantees that
 * entering a context never reuses ScriptManager's existing Java-enabled context.
 * No native/game objects are passed across the JSON boundary.
 */
public final class ManagedRuntime {
    private ManagedRuntime() {}
    private static final int MAX_MODS = 32;
    private static final Map<String, Mod> mods = new HashMap<String, Mod>();
    private static final ExecutorService worker = Executors.newSingleThreadExecutor(new ThreadFactory() {
        public Thread newThread(Runnable task) {
            Thread t = new Thread(task, "NexusManaged");
            t.setDaemon(true);
            return t;
        }
    });
    private static volatile boolean stopped;
    private static final class Limit extends Error {
        private static final long serialVersionUID = 1L;
    }
    private static final class Budget extends ContextFactory {
        private int remaining;
        Budget(int remaining) { this.remaining = remaining; }
        @Override protected void observeInstructionCount(Context cx, int count) {
            remaining -= count;
            if (remaining <= 0 || Thread.currentThread().isInterrupted()) throw new Limit();
        }
        @Override protected Context makeContext() {
            Context cx = super.makeContext();
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_1_8);
            cx.setMaximumInterpreterStackDepth(128);
            cx.setInstructionObserverThreshold(1000);
            cx.setClassShutter(new ClassShutter() {
                public boolean visibleToScripts(String name) { return false; }
            });
            return cx;
        }
    }
    private static final class Mod {
        final ScriptableObject scope;
        final Map<String, List<Function>> listeners = new LinkedHashMap<String, List<Function>>();
        final List<String> messages = new ArrayList<String>();
        boolean registering = true;
        int count;
        Mod(Context cx, String id, final boolean allowMessages) {
            scope = cx.initSafeStandardObjects();
            Scriptable api = cx.newObject(scope);
            ScriptableObject.putProperty(api, "id", id);
            ScriptableObject.putProperty(api, "on", new BaseFunction(scope, ScriptableObject.getFunctionPrototype(scope)) {
                @Override public Object call(Context cx, Scriptable parent, Scriptable self, Object[] args) {
                    if (!registering || count >= 64 || args.length != 2 || !(args[0] instanceof String)
                            || !validEvent((String)args[0]) || !(args[1] instanceof Function)) {
                        throw Context.reportRuntimeError("Invalid subscription");
                    }
                    String name = (String)args[0];
                    if (!listeners.containsKey(name)) listeners.put(name, new ArrayList<Function>());
                    listeners.get(name).add((Function)args[1]);
                    count++;
                    return Undefined.instance;
                }
            });
            ScriptableObject.putProperty(api, "message", new BaseFunction(scope, ScriptableObject.getFunctionPrototype(scope)) {
                @Override public Object call(Context cx, Scriptable parent, Scriptable self, Object[] args) {
                    if (!allowMessages || args.length != 1 || !(args[0] instanceof CharSequence)
                            || ((CharSequence)args[0]).length() > 256 || messages.size() >= 4) {
                        throw Context.reportRuntimeError("Message denied");
                    }
                    messages.add(args[0].toString());
                    return Undefined.instance;
                }
            });
            ScriptableObject.putProperty(scope, "Nexus", api);
        }
        String response() {
            String reply = "{\"ok\":true,\"events\":" + array(listeners.keySet()) + ",\"messages\":" + array(messages) + "}";
            messages.clear();
            return reply;
        }
        void emit(Context cx, String event, String json) throws JsonParser.ParseException {
            List<Function> handlers = listeners.get(event);
            if (handlers == null) return;
            Object parsed = new JsonParser(cx, scope).parseValue(json);
            if (!(parsed instanceof NativeArray) || ((NativeArray)parsed).getLength() > 32)
                throw new IllegalArgumentException();
            Object[] args = cx.getElements((NativeArray)parsed);
            for (Function fn : handlers) fn.call(cx, scope, scope, args);
        }
    }
    private static boolean validEvent(String name) {
        return name != null && name.matches("[A-Za-z][A-Za-z0-9_.-]{0,63}");
    }
    private static String array(Collection<String> values) {
        StringBuilder result = new StringBuilder("[");
        for (String value : values) {
            if (result.length() > 1) result.append(',');
            result.append('"');
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                if (c == '"' || c == '\\') result.append('\\');
                if (c < 32 || (c >= 0xd800 && c <= 0xdfff))
                    result.append(String.format(Locale.US, "\\u%04x", (int)c));
                else result.append(c);
            }
            result.append('"');
        }
        return result.append(']').toString();
    }
    private static String failed(String code) {
        return "{\"ok\":false,\"error\":\"" + code + "\"}";
    }
    public static String load(String id, String source, boolean allowMessages) {
        if (source == null || source.length() > 65536) return failed("source");
        return run(id, source, allowMessages, null, null);
    }
    public static String dispatch(String id, String event, String argsJson) {
        if (!validEvent(event) || argsJson == null || argsJson.length() > 8192) return failed("arguments");
        return run(id, null, false, event, argsJson);
    }
    public static String unload(String id) {
        if (id == null) return failed("id");
        return run(id, null, false, null, null);
    }
    public static void reset() { run(null, null, false, null, null); }

    // Single outstanding call. A native operation stuck outside Rhino's instruction
    // observer trips a circuit breaker instead of accumulating background workers.
    private static synchronized String run(final String id, final String source,
            final boolean allowMessages, final String event, final String json) {
        if (stopped) return failed("runtime-stopped");
        if (id == null ? source != null || event != null : !id.matches("[a-zA-Z0-9_.-]{1,64}"))
            return failed("id");
        Future<String> result = worker.submit(new java.util.concurrent.Callable<String>() {
            public String call() {
                if (id == null) {
                    mods.clear();
                    return "{\"ok\":true,\"messages\":[]}";
                }
                if (source == null && event == null) {
                    mods.remove(id);
                    return "{\"ok\":true,\"messages\":[]}";
                }
                Mod mod = mods.get(id);
                if (source != null && (mod != null || mods.size() >= MAX_MODS)) return failed("unavailable-id");
                if (source == null && mod == null) return failed("missing");
                Budget factory = new Budget(source != null ? 250000 : 50000);
                Context cx = factory.enterContext();
                try {
                    if (source != null) {
                        mod = new Mod(cx, id, allowMessages);
                        cx.evaluateString(mod.scope, source, id, 1, null);
                        mod.registering = false;
                        mods.put(id, mod);
                    } else {
                        mod.emit(cx, event, json);
                    }
                    return mod.response();
                } catch (Limit limit) {
                    mods.remove(id);
                    return failed("budget");
                } catch (StackOverflowError limit) {
                    mods.remove(id);
                    return failed("stack");
                } catch (Exception badScript) {
                    mods.remove(id);
                    return failed("script");
                } finally {
                    Context.exit();
                    if (stopped) mods.clear();
                }
            }
        });
        try {
            return result.get(source == null ? 100 : 2000, TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (TimeoutException timeout) {
            // Stop accepting work until launcher restart.
        } catch (ExecutionException fatal) {
            // A host error may have left inconsistent state.
        }
        stopped = true;
        result.cancel(true);
        worker.shutdownNow();
        return failed("runtime-stopped");
    }
}
