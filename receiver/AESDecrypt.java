////////////////////////////////////////////////////
// nguoi3 - Giai ma file bang AES va lam giao dien Receiver
////////////////////////////////////////////////////
package receiver;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.file.Files;

public class AESDecrypt {
    private static final String AES_TRANSFORMATION = "AES/CBC/PKCS5Padding";

    public byte[] decrypt(File encryptedFile, byte[] aesKeyBytes, File ivFile) throws Exception {
        if (encryptedFile == null || !encryptedFile.isFile()) {
            throw new IllegalArgumentException("File mahoa.aes khong hop le.");
        }
        if (ivFile == null || !ivFile.isFile()) {
            throw new IllegalArgumentException("File iv.bin khong hop le.");
        }
        if (aesKeyBytes == null || aesKeyBytes.length != 16) {
            throw new IllegalArgumentException("Khoa AES sau khi giai RSA khong dung 16 bytes.");
        }

        byte[] encryptedData = Files.readAllBytes(encryptedFile.toPath());
        byte[] iv = Files.readAllBytes(ivFile.toPath());
        if (iv.length != 16) {
            throw new IllegalArgumentException("IV phai dung 16 bytes.");
        }

        SecretKeySpec secretKeySpec = new SecretKeySpec(aesKeyBytes, "AES");
        Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, new IvParameterSpec(iv));
        return cipher.doFinal(encryptedData);
    }
}
