import java.io.*;
import org.mozilla.javascript.*;

/** Run from the Nexus-Minecraft-PE checkout against the launcher interpreter. */
public final class EngineIntegration {
    public static void main(String[] args) throws Exception {
        Context cx = Context.enter();
        try {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);
            Scriptable scope = cx.initStandardObjects();
            cx.evaluateString(scope, "var print=function(t){java.lang.System.out.println(String(t));};" +
                "var load=function(file){var src=new java.lang.String(java.nio.file.Files.readAllBytes(" +
                "new java.io.File(file).toPath()),'UTF-8'); (0,eval)(String(src));};", "setup", 1, null);
            for (String path : args) {
                Reader in = new InputStreamReader(new FileInputStream(path), "UTF-8");
                try { cx.evaluateReader(scope, in, path, 1, null); }
                finally { in.close(); }
            }
        } finally { Context.exit(); }
    }
}
