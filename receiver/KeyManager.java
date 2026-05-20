////////////////////////////////////////////////////
// nguoi1 - Quan ly khoa RSA va sinh cap khoa
////////////////////////////////////////////////////
package receiver;

import java.io.File;
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class KeyManager {
    public static void savePublicKey(PublicKey publicKey, File file) throws Exception {
        Files.write(file.toPath(), publicKey.getEncoded());
    }

    public static void savePrivateKey(PrivateKey privateKey, File file) throws Exception {
        Files.write(file.toPath(), privateKey.getEncoded());
    }

    public static PublicKey loadPublicKey(File file) throws Exception {
        byte[] keyBytes = Files.readAllBytes(file.toPath());
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }

    public static PrivateKey loadPrivateKey(File file) throws Exception {
        byte[] keyBytes = Files.readAllBytes(file.toPath());
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(keySpec);
    }
}
