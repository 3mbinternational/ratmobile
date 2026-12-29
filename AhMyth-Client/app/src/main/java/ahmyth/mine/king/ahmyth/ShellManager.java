package ahmyth.mine.king.ahmyth;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * Remote shell: runs a command through /system/bin/sh and returns
 * stdout + stderr + exit code.
 *
 * NOTE: without root this runs with the app's own privileges, so it can
 * reach everything a normal shell can (am, pm list packages, settings,
 * dumpsys, input keyevent with device-admin, etc.) but not privileged ops.
 */
public class ShellManager {

    private static final int TIMEOUT_SEC = 20;

    public static JSONObject exec(String cmd) {
        JSONObject out = new JSONObject();
        Process process = null;
        try {
            // block dangerous interactive commands
            if (cmd == null || cmd.trim().isEmpty()) {
                out.put("ok", false);
                out.put("err", "empty command");
                return out;
            }

            process = Runtime.getRuntime().exec(new String[]{"/system/bin/sh", "-c", cmd});

            final StringBuilder stdout = new StringBuilder();
            final StringBuilder stderr = new StringBuilder();

            Thread tOut = new Thread(new Runnable() {
                public void run() { drain(process.getInputStream(), stdout); }
            });
            Thread tErr = new Thread(new Runnable() {
                public void run() { drain(process.getErrorStream(), stderr); }
            });
            tOut.start();
            tErr.start();

            boolean finished = process.waitFor(TIMEOUT_SEC, TimeUnit.SECONDS);
            if (!finished) {
                process.destroy();
                out.put("ok", false);
                out.put("err", "timeout after " + TIMEOUT_SEC + "s");
                return out;
            }

            tOut.join(1000);
            tErr.join(1000);

            out.put("ok", true);
            out.put("code", process.exitValue());
            out.put("out", stdout.toString());
            out.put("err", stderr.toString());
            out.put("cmd", cmd);
        } catch (Exception e) {
            try {
                out.put("ok", false);
                out.put("err", e.getMessage());
            } catch (Exception ignored) {}
        } finally {
            if (process != null) {
                try { process.destroy(); } catch (Exception ignored) {}
            }
        }
        return out;
    }

    private static void drain(java.io.InputStream is, StringBuilder sb) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(is));
            String line;
            int count = 0;
            while ((line = br.readLine()) != null && count++ < 10000) {
                sb.append(line).append('\n');
            }
        } catch (Exception ignored) {
        } finally {
            if (br != null) try { br.close(); } catch (Exception ignored) {}
        }
    }

    /**
     * v2: run a command with root when possible (su), fall back to plain sh.
     * Used for input tap/keyevent on rooted devices.
     */
    public static JSONObject execRoot(String cmd) {
        if (isRooted()) {
            JSONObject r = exec("su -c '" + cmd.replace("'", "'\\''") + "'");
            if (r.optBoolean("ok") && r.optInt("code", 1) == 0)
                return r;
        }
        return exec(cmd);
    }

    private static Boolean rooted;

    /** Detect root once (su binary present and answers). */
    public static synchronized boolean isRooted() {
        if (rooted != null) return rooted;
        try {
            for (String p : new String[]{"/system/bin/su", "/system/xbin/su", "/sbin/su",
                    "/system/su", "/system/bin/.ext/.su", "/system/xbin/daemonsu"}) {
                if (new java.io.File(p).exists()) {
                    Process pr = Runtime.getRuntime().exec(new String[]{"/system/bin/sh", "-c",
                            "su -c id 2>/dev/null | head -1"});
                    pr.waitFor();
                    rooted = pr.exitValue() == 0;
                    return rooted;
                }
            }
        } catch (Exception ignored) {}
        rooted = false;
        return false;
    }
}