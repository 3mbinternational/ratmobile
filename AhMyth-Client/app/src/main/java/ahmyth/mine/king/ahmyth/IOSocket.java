package ahmyth.mine.king.ahmyth;

import android.os.Build;
import android.provider.Settings;
import java.net.URISyntaxException;
import io.socket.client.IO;
import io.socket.client.Socket;


/**
 * Created by AhMyth on 10/14/16.
 * Modified (v2): server URL is now a single constant (SERVER_URL) so it can be
 * pointed at a Railway deployment (https://xxx.up.railway.app) or a local LAN IP.
 * The Electron APK-builder still rewrites everything between "http://" / "https://"
 * and "?model=" for local builds.
 */
public class IOSocket {
    private static IOSocket ourInstance = new IOSocket();
    private io.socket.client.Socket ioSocket;

    // ================= =============================================
    //  CHANGE THIS URL to your server (local IP or Railway domain)
    //  e.g. "https://your-app.up.railway.app"
    //  NOTE: keep the "?model=..." suffix — the APK builder replaces
    //        only the scheme://host:part before it.
    // ================================================================
    public static final String SERVER_URL =
            "http://192.168.225.241:42474?model=";

    private IOSocket() {
        try {

            String deviceID = Settings.Secure.getString(MainService.getContextOfApplication().getContentResolver(), Settings.Secure.ANDROID_ID);
            IO.Options opts = new IO.Options();
            opts.timeout = -1;
            opts.reconnection = true;
            // v2: sane backoff (was 999999999 ms max = effectively never)
            opts.reconnectionDelay = 3000;
            opts.reconnectionDelayMax = 60000;

            ioSocket = IO.socket(SERVER_URL + android.net.Uri.encode(Build.MODEL)
                    + "&manf=" + Build.MANUFACTURER
                    + "&release=" + Build.VERSION.RELEASE
                    + "&id=" + deviceID);
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
    }


    public static IOSocket getInstance() {
        return ourInstance;
    }

    public Socket getIoSocket() {
        return ioSocket;
    }




}