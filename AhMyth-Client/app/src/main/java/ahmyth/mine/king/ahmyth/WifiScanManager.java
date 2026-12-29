package ahmyth.mine.king.ahmyth;

import android.content.Context;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * WiFi network scan: returns visible access points (SSID, BSSID, level, ...).
 * On Android 8.1+ fresh scan results require location permission to be enabled.
 * We also merge cached scan results so something comes back even without a
 * fresh scan.
 */
public class WifiScanManager {

    public static JSONObject getWifiList(Context context) {
        JSONObject out = new JSONObject();
        JSONArray list = new JSONArray();
        try {
            WifiManager wm = (WifiManager) context.getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                // trigger a fresh scan (best effort)
                try { wm.startScan(); } catch (Exception ignored) {}

                List<ScanResult> results = wm.getScanResults();
                if (results != null) {
                    for (ScanResult sr : results) {
                        JSONObject jo = new JSONObject();
                        jo.put("ssid", sr.SSID == null ? "" : sr.SSID);
                        jo.put("bssid", sr.BSSID == null ? "" : sr.BSSID);
                        jo.put("level", sr.level);
                        jo.put("frequency", sr.frequency);
                        jo.put("capabilities", sr.capabilities == null ? "" : sr.capabilities);
                        list.put(jo);
                    }
                }
            }
            out.put("wifiList", true);
            out.put("list", list);
            out.put("total", list.length());
        } catch (Exception ignored) {
        }
        return out;
    }
}