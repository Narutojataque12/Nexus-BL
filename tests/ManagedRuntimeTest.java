import com.nexus.runtime.ManagedRuntime;
import org.mozilla.javascript.Context;

public final class ManagedRuntimeTest {
    private static int checks;
    private static void check(String response, String expected) {
        if (!response.contains(expected)) throw new AssertionError(response + " expected " + expected);
        checks++;
    }
    public static void main(String[] args) {
        // Simulate invocation from an already active ModPE context.
        Context parent = Context.enter();
        try {
            parent.initStandardObjects();
            ManagedRuntime.reset();
            check(ManagedRuntime.load("a", "var x=8; Nexus.on('tick', function(t){ Nexus.message(Nexus.id+':'+(x+=t)); });", true),
                    "\"events\":[\"tick\"]");
            check(ManagedRuntime.load("b", "if (typeof java!='undefined'||typeof Packages!='undefined'||typeof x!='undefined') throw Error();", false), "\"ok\":true");
            check(ManagedRuntime.load("a", "", true), "unavailable-id");
            check(ManagedRuntime.dispatch("a","tick","[3]"), "a:11");
            check(ManagedRuntime.dispatch("a","tick","[2]"), "a:13");
            check(ManagedRuntime.load("c", "Nexus.message('denied');", false), "\"ok\":false");
            check(ManagedRuntime.load("c", "Nexus.on('tick', function(){ Nexus.message('denied'); });", false), "\"ok\":true");
            check(ManagedRuntime.dispatch("c","tick","[]"), "\"ok\":false");
            check(ManagedRuntime.dispatch("c","tick","[]"), "missing");
            check(ManagedRuntime.load("c", "while(true){}", false), "budget");
            check(ManagedRuntime.load("c", "Nexus.on('tick', function(){ while(true){} });", false), "\"ok\":true");
            check(ManagedRuntime.dispatch("c","tick","[]"), "budget");
            check(ManagedRuntime.load("c", "for(var i=0;i<5;i++)Nexus.message('hello');", true), "\"ok\":false");
            check(ManagedRuntime.load("d", "Nexus.message('abc\\n\\\"');", true), "abc\\n".replace("\\n","\\u000a") + "\\\"");
            check(ManagedRuntime.load("e", "Nexus.on('tick',function(){});", false), "\"ok\":true");
            check(ManagedRuntime.dispatch("e","tick","{}"), "\"ok\":false");
            check(ManagedRuntime.dispatch("a","tick","[1]"), "a:14");
            check(ManagedRuntime.unload("a"), "\"ok\":true");
            check(ManagedRuntime.dispatch("a","tick","[1]"), "missing");
            check(ManagedRuntime.load("a", "Nexus.message(typeof x);", true), "undefined");
            check(ManagedRuntime.load("a?", "", true), "\"ok\":false");
            check(ManagedRuntime.load("f", new String(new char[65537]), true), "source");
            ManagedRuntime.reset();
            check(ManagedRuntime.dispatch("b","tick","[]"), "missing");
            System.out.println("PASS " + checks + " managed runtime assertions");
        } finally {
            Context.exit();
        }
    }
}
