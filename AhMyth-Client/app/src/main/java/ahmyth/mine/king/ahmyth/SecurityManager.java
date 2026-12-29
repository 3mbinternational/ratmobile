package ahmyth.mine.king.ahmyth;

import android.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES-128-CBC encryption for the AhMyth command protocol (v2).
 * The same key/IV is embedded in the server (AhMyth-Server-Web) so that
 * orders and responses exchanged over socket.io are no longer plaintext.
 */
public class SecurityManager {

    private static final byte[] KEY = "AhMythV2AesKey12".getBytes(); // 16 bytes
    private static final byte[] IV  = "AhMythV2InitVec1".getBytes(); // 16 bytes

    private SecurityManager() {}

    /** Encrypt a JSON string -> base64(AES/CBC/PKCS5Padding) */
    public static String enc(String json) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY, "AES"), new IvParameterSpec(IV));
            byte[] out = cipher.doFinal(json.getBytes("UTF-8"));
            return Base64.encodeToString(out, Base64.NO_WRAP);
        } catch (Exception e) {
            return json; // fail-open: never lose the command
        }
    }

    /** Decrypt base64(AES/CBC/PKCS5Padding) -> JSON string */
    public static String dec(String b64) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(KEY, "AES"), new IvParameterSpec(IV));
            byte[] out = cipher.doFinal(Base64.decode(b64, Base64.NO_WRAP));
            return new String(out, "UTF-8");
        } catch (Exception e) {
            return null;
        }
    }

    /** base64 encode raw bytes (for binary payloads inside JSON) */
    public static String bytesToB64(byte[] data) {
        return Base64.encodeToString(data, Base64.NO_WRAP);
    }

    /** base64 decode to raw bytes */
    public static byte[] b64ToBytes(String b64) {
        return Base64.decode(b64, Base64.NO_WRAP);
    }
}