package sender;

import javax.crypto.Cipher;
import java.security.PublicKey;

public class RSAEncrypt {
    public static byte[] encryptAESKey(byte[] aesKeyBytes, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return cipher.doFinal(aesKeyBytes);
    }
}
