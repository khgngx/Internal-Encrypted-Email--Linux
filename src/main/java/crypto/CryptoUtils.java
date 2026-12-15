package crypto;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * CryptoUtils: hỗ trợ mã hóa + chữ ký số.
 * - AES-256-GCM: mã hóa/giải mã nội dung mail có xác thực (hỗ trợ tương thích ngược AES-ECB cũ).
 * - RSA-OAEP-SHA256: bọc/giải bọc AES key, SHA256withRSA cho ký/verify.
 */
public class CryptoUtils {

    private static final String AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String AES_GCM_PREFIX = "GCM:";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;

    private static final String RSA_OAEP_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final String RSA_OAEP_PREFIX = "OAEP:";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    // Tạo AES key 256-bit
    public static SecretKey generateAESKey() throws Exception {
        KeyGenerator gen = KeyGenerator.getInstance("AES");
        gen.init(256, SECURE_RANDOM);
        return gen.generateKey();
    }

    // Mã hóa AES-256-GCM với IV ngẫu nhiên 12-byte (Base64 output có prefix GCM:)
    public static String encryptAES(String plainText, SecretKey key) throws Exception {
        byte[] iv = new byte[GCM_IV_LENGTH];
        SECURE_RANDOM.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        byte[] combined = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        return AES_GCM_PREFIX + Base64.getEncoder().encodeToString(combined);
    }

    // Giải mã AES-GCM (có fallback giải mã bản AES-ECB cũ để tương thích ngược)
    public static String decryptAES(String cipherText, SecretKey key) throws Exception {
        if (cipherText == null) {
            throw new IllegalArgumentException("Cipher text cannot be null");
        }
        String trimmed = cipherText.trim();
        if (trimmed.startsWith(AES_GCM_PREFIX)) {
            byte[] combined = Base64.getDecoder().decode(trimmed.substring(AES_GCM_PREFIX.length()));
            if (combined.length <= GCM_IV_LENGTH) {
                throw new IllegalArgumentException("Invalid AES-GCM ciphertext");
            }
            byte[] iv = new byte[GCM_IV_LENGTH];
            byte[] encrypted = new byte[combined.length - GCM_IV_LENGTH];
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH);
            System.arraycopy(combined, GCM_IV_LENGTH, encrypted, 0, encrypted.length);

            Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
        }

        // Legacy fallback for previously encrypted AES/ECB messages
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decoded = Base64.getDecoder().decode(trimmed);
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    // Bọc AES key bằng RSA-OAEP-SHA256 PublicKey
    public static String wrapKeyRSA(SecretKey key, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
        cipher.init(Cipher.WRAP_MODE, publicKey);
        byte[] wrapped = cipher.wrap(key);
        return RSA_OAEP_PREFIX + Base64.getEncoder().encodeToString(wrapped);
    }

    // Giải bọc AES key bằng RSA PrivateKey (ưu tiên OAEP, fallback PKCS1 cũ)
    public static SecretKey unwrapKeyRSA(String wrappedKey, PrivateKey privateKey) throws Exception {
        if (wrappedKey == null) {
            throw new IllegalArgumentException("Wrapped key cannot be null");
        }
        String trimmed = wrappedKey.trim();
        if (trimmed.startsWith(RSA_OAEP_PREFIX)) {
            Cipher cipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
            cipher.init(Cipher.UNWRAP_MODE, privateKey);
            byte[] decoded = Base64.getDecoder().decode(trimmed.substring(RSA_OAEP_PREFIX.length()));
            return (SecretKey) cipher.unwrap(decoded, "AES", Cipher.SECRET_KEY);
        }

        // Legacy fallback for previously wrapped RSA/PKCS1 keys
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.UNWRAP_MODE, privateKey);
        byte[] decoded = Base64.getDecoder().decode(trimmed);
        return (SecretKey) cipher.unwrap(decoded, "AES", Cipher.SECRET_KEY);
    }

    // Tạo chữ ký số bằng RSA
    public static String sign(String message, PrivateKey privateKey) throws Exception {
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(privateKey, SECURE_RANDOM);
        sig.update(message.getBytes(StandardCharsets.UTF_8));
        byte[] signature = sig.sign();
        return Base64.getEncoder().encodeToString(signature);
    }

    // Xác minh chữ ký số
    public static boolean verify(String message, String signatureBase64, PublicKey publicKey) throws Exception {
        if (message == null || signatureBase64 == null || publicKey == null) {
            return false;
        }
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(publicKey);
        sig.update(message.getBytes(StandardCharsets.UTF_8));
        byte[] signature = Base64.getDecoder().decode(signatureBase64.trim());
        return sig.verify(signature);
    }
}
