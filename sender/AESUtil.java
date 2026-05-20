package sender;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

public class AESUtil {
    private static final String AES_TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int AES_KEY_SIZE_BYTES = 16;
    private static final int IV_SIZE_BYTES = 16;

    public static class AESEncryptionResult {
        private final byte[] encryptedData;
        private final byte[] iv;

        public AESEncryptionResult(byte[] encryptedData, byte[] iv) {
            this.encryptedData = encryptedData;
            this.iv = iv;
        }

        public byte[] getEncryptedData() {
            return encryptedData;
        }

        public byte[] getIv() {
            return iv;
        }
    }

    public static AESEncryptionResult encrypt(byte[] plainData, byte[] aesKeyBytes) throws Exception {
        validateAESKey(aesKeyBytes);

        byte[] iv = new byte[IV_SIZE_BYTES];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(iv);

        SecretKey secretKey = new SecretKeySpec(aesKeyBytes, "AES");
        Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));

        byte[] encryptedData = cipher.doFinal(plainData);
        return new AESEncryptionResult(encryptedData, iv);
    }

    public static void validateAESKey(byte[] aesKeyBytes) {
        if (aesKeyBytes == null || aesKeyBytes.length != AES_KEY_SIZE_BYTES) {
            throw new IllegalArgumentException("Khoa AES phai dung 16 bytes (128 bit).");
        }
    }
}
