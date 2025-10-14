package in.getepay.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Utility class for AES encryption and decryption using CBC mode with PKCS5 padding.
 * <p>
 * Provides methods to encrypt a plain JSON string to a hex string and decrypt a hex string
 * back to plain JSON. Keys and IVs are provided as Base64-encoded strings.
 * </p>
 */
public class AesUtil {

    /**
     * Encrypts the given plain JSON string using AES/CBC/PKCS5Padding.
     *
     * @param plainJson the plaintext JSON string to encrypt
     * @param base64Key the Base64-encoded AES key (256-bit recommended)
     * @param base64Iv  the Base64-encoded initialization vector (16 bytes)
     * @return the encrypted data as a hexadecimal string
     * @throws Exception if any encryption error occurs
     */
    public static String encryptHex(String plainJson, String base64Key, String base64Iv) throws Exception {
        byte[] key = Base64.getDecoder().decode(base64Key);
        byte[] iv = Base64.getDecoder().decode(base64Iv);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        byte[] enc = cipher.doFinal(plainJson.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(enc);
    }

    /**
     * Decrypts the given hexadecimal AES-encrypted string.
     *
     * @param hexCipher the encrypted hex string
     * @param base64Key the Base64-encoded AES key used during encryption
     * @param base64Iv  the Base64-encoded initialization vector used during encryption
     * @return the decrypted JSON string
     * @throws Exception if any decryption error occurs
     */
    public static String decryptHex(String hexCipher, String base64Key, String base64Iv) throws Exception {
        byte[] key = Base64.getDecoder().decode(base64Key);
        byte[] iv = Base64.getDecoder().decode(base64Iv);
        byte[] cipherBytes = hexToBytes(hexCipher);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        byte[] dec = cipher.doFinal(cipherBytes);
        return new String(dec, StandardCharsets.UTF_8);
    }

    /**
     * Converts a byte array to a hexadecimal string.
     *
     * @param bytes the byte array
     * @return the hexadecimal representation of the byte array
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    /**
     * Converts a hexadecimal string to a byte array.
     *
     * @param s the hex string
     * @return the corresponding byte array
     */
    private static byte[] hexToBytes(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
}
