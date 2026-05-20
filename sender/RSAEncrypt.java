package sender;

import javax.crypto.Cipher;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;

public class RSAEncrypt {
    public static byte[] encryptAESKey(byte[] aesKeyBytes, PublicKey publicKey) throws Exception {
        System.out.println("========== SENDER - RSA ENCRYPT AES KEY ==========");
        System.out.println("m = AES key ban dau truoc khi RSA encrypt.");
        System.out.println("m bytes length: " + aesKeyBytes.length);
        System.out.println("m bytes hex: " + bytesToHex(aesKeyBytes));
        System.out.println("m text: " + new String(aesKeyBytes, StandardCharsets.UTF_8));

        if (publicKey instanceof RSAPublicKey) {
            RSAPublicKey rsaPublicKey = (RSAPublicKey) publicKey;
            BigInteger n = rsaPublicKey.getModulus();
            BigInteger e = rsaPublicKey.getPublicExponent();

            System.out.println("Public key algorithm: " + publicKey.getAlgorithm());
            System.out.println("Public key format: " + publicKey.getFormat());
            System.out.println("n = modulus RSA trong public.key.");
            System.out.println("n bit length: " + n.bitLength());
            System.out.println("n hex: " + n.toString(16).toUpperCase());
            System.out.println("n decimal rut gon: " + shortDecimal(n));
            System.out.println("e = public exponent trong public.key.");
            System.out.println("e hex: " + e.toString(16).toUpperCase());
            System.out.println("e decimal: " + e);
            System.out.println("PUBLIC KEY = (n, e)");
            System.out.println("Sender tao block PKCS#1: m_padded = 00 02 [padding random] 00 [m].");
            System.out.println("Sau do tinh ve mat toan hoc: c = m_padded^e mod n.");
            System.out.println("c se duoc ghi ra file output/key.rsa.");
        }

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] encryptedAESKey = cipher.doFinal(aesKeyBytes);

        BigInteger c = new BigInteger(1, encryptedAESKey);
        System.out.println("c = ban ma RSA sau khi encrypt.");
        System.out.println("c bytes length: " + encryptedAESKey.length);
        System.out.println("c bytes hex: " + bytesToHex(encryptedAESKey));
        System.out.println("c decimal rut gon: " + shortDecimal(c));
        System.out.println("File key.rsa chinh la c duoi dang byte[].");
        System.out.println("==================================================");

        return encryptedAESKey;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (byte value : bytes) {
            builder.append(String.format("%02X ", value));
        }
        return builder.toString().trim();
    }

    private static String shortDecimal(BigInteger value) {
        String decimal = value.toString();
        if (decimal.length() <= 80) {
            return decimal;
        }
        return decimal.substring(0, 40) + "..." + decimal.substring(decimal.length() - 40)
                + " (" + decimal.length() + " chu so)";
    }
}
