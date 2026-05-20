////////////////////////////////////////////////////
// nguoi1 - Quan ly khoa RSA va sinh cap khoa
////////////////////////////////////////////////////
package receiver;

import java.io.File;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

public class RSAKeyGenerator {
    private static final int RSA_KEY_SIZE = 2048;

    public KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(RSA_KEY_SIZE);
        return keyPairGenerator.generateKeyPair();
    }

    public void generateAndSaveKeys(File outputDir) throws Exception {
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IllegalStateException("Khong tao duoc thu muc output.");
        }

        KeyPair keyPair = generateKeyPair();
        KeyManager.savePublicKey(keyPair.getPublic(), new File(outputDir, "public.key"));
        KeyManager.savePrivateKey(keyPair.getPrivate(), new File(outputDir, "private.key"));
    }
}
