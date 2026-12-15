package crypto;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.*;
import java.security.spec.*;
import java.util.Set;

/**
 * KeyUtil: tiện ích quản lý RSA KeyPair (tạo, lưu, đọc).
 */
public class KeyUtil {

    private static final int MIN_RSA_KEY_SIZE = 2048;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    // Sinh cặp khóa RSA (2048-bit hoặc 4096-bit)
    public static KeyPair generateRSAKeyPair(int keySize) throws Exception {
        if (keySize < MIN_RSA_KEY_SIZE) {
            throw new IllegalArgumentException("RSA key size must be at least " + MIN_RSA_KEY_SIZE + " bits");
        }
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(keySize, SECURE_RANDOM);
        return gen.generateKeyPair();
    }

    // Lưu PrivateKey ra file với quyền truy cập chỉ chủ sở hữu (0600 trên POSIX)
    public static void savePrivateKey(PrivateKey privateKey, String filename) throws Exception {
        Path path = Paths.get(filename);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(privateKey.getEncoded());
        try (FileOutputStream fos = new FileOutputStream(path.toFile())) {
            fos.write(spec.getEncoded());
        }
        try {
            Set<PosixFilePermission> ownerOnly = PosixFilePermissions.fromString("rw-------");
            Files.setPosixFilePermissions(path, ownerOnly);
        } catch (UnsupportedOperationException ignored) {
            // Non-POSIX filesystems (e.g., Windows)
        }
    }

    // Lưu PublicKey ra file
    public static void savePublicKey(PublicKey publicKey, String filename) throws Exception {
        Path path = Paths.get(filename);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        X509EncodedKeySpec spec = new X509EncodedKeySpec(publicKey.getEncoded());
        try (FileOutputStream fos = new FileOutputStream(path.toFile())) {
            fos.write(spec.getEncoded());
        }
    }

    // Đọc PrivateKey từ file
    public static PrivateKey loadPrivateKey(String filename) throws Exception {
        try (FileInputStream fis = new FileInputStream(filename)) {
            byte[] bytes = fis.readAllBytes();
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(bytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        }
    }

    // Đọc PublicKey từ file
    public static PublicKey loadPublicKey(String filename) throws Exception {
        try (FileInputStream fis = new FileInputStream(filename)) {
            byte[] bytes = fis.readAllBytes();
            X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePublic(spec);
        }
    }
}
