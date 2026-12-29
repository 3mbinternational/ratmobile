package ahmyth.mine.king.ahmyth;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * Lists installed applications (name, package, version, system/user).
 * On Android 11+ (API 30) this needs the QUERY_ALL_PACKAGES permission
 * to see everything; otherwise only visible/queriable packages.
 */
public class AppListManager {

    private static final int MAX_APPS = 1000;

    public static JSONObject getAppList(Context context) {
        JSONObject out = new JSONObject();
        JSONArray list = new JSONArray();
        try {
            PackageManager pm = context.getPackageManager();
            List<PackageInfo> packages = pm.getInstalledPackages(0);
            int count = 0;
            for (PackageInfo pi : packages) {
                if (count++ >= MAX_APPS) break;
                ApplicationInfo ai = pi.applicationInfo;
                if (ai == null) continue;

                JSONObject jo = new JSONObject();
                jo.put("pkg", pi.packageName);
                jo.put("name", pm.getApplicationLabel(ai).toString());
                jo.put("version", pi.versionName == null ? "" : pi.versionName);
                jo.put("system", (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0);
                list.put(jo);
            }
            out.put("appList", true);
            out.put("list", list);
            out.put("total", list.length());
        } catch (Exception ignored) {
        }
        return out;
    }
}