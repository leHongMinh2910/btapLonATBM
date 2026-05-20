////////////////////////////////////////////////////
// nguoi2 - Giai ma khoa AES bang RSA
////////////////////////////////////////////////////
package receiver;

import javax.crypto.Cipher;
import java.io.File;
import java.nio.file.Files;
import java.security.PrivateKey;

public class RSADecrypt {
    public byte[] decryptAESKey(File encryptedKeyFile, File privateKeyFile) throws Exception {
        if (encryptedKeyFile == null || !encryptedKeyFile.isFile()) {
            throw new IllegalArgumentException("File key.rsa khong hop le.");
        }
        if (privateKeyFile == null || !privateKeyFile.isFile()) {
            throw new IllegalArgumentException("File private.key khong hop le.");
        }

        PrivateKey privateKey = KeyManager.loadPrivateKey(privateKeyFile);
        byte[] encryptedKey = Files.readAllBytes(encryptedKeyFile.toPath());

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        return cipher.doFinal(encryptedKey);
    }
}
