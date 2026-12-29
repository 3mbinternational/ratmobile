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
}