////////////////////////////////////////////////////
// nguoi2 - Giai ma khoa AES bang RSA
////////////////////////////////////////////////////
package receiver;

import javax.crypto.Cipher;
import java.io.File;
import java.math.BigInteger;
import java.nio.file.Files;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPrivateKey;

public class RSADecrypt {
    public byte[] decryptAESKey(File encryptedKeyFile, File privateKeyFile) throws Exception {
        // Input 1: file key.rsa - day la khoa AES KB da bi ma hoa bang public.key.
        if (encryptedKeyFile == null || !encryptedKeyFile.isFile()) {
            throw new IllegalArgumentException("File key.rsa khong hop le.");
        }

        // Input 2: file private.key - day la khoa bi mat RSA cua Receiver.
        // Chi private.key dung cap voi public.key moi giai ma duoc key.rsa.
        if (privateKeyFile == null || !privateKeyFile.isFile()) {
            throw new IllegalArgumentException("File private.key khong hop le.");
        }

        // Doc private.key tu file va chuyen thanh doi tuong PrivateKey cua Java.
        PrivateKey privateKey = KeyManager.loadPrivateKey(privateKeyFile);

        // Doc toan bo byte trong file key.rsa.
        byte[] encryptedKey = Files.readAllBytes(encryptedKeyFile.toPath());

        System.out.println("========== NGUOI 2 - RSA DECRYPT AES KEY ==========");
        System.out.println("Input key.rsa file: " + encryptedKeyFile.getPath());
        System.out.println("Input key.rsa bytes length: " + encryptedKey.length);
        System.out.println("Input key.rsa bytes hex: " + bytesToHex(encryptedKey));
        System.out.println("Private key file: " + privateKeyFile.getPath());
        System.out.println("Private key algorithm: " + privateKey.getAlgorithm());
        System.out.println("Private key format: " + privateKey.getFormat());
        System.out.println("Private key bytes length: " + privateKey.getEncoded().length);
        System.out.println("Private key bytes hex: " + bytesToHex(privateKey.getEncoded()));

        // Phan giai thich toan hoc RSA:
        // Public key gom (n, e), Sender da dung (n, e) de ma hoa AES key:
        //      c = m^e mod n
        // Private key gom (n, d), Receiver dung (n, d) de giai ma key.rsa:
        //      m = c^d mod n
        //
        // Chu y: Cipher RSA cua Java co them padding PKCS#1.
        // Phep c^d mod n se cho ra block da duoc unpad, con cipher.doFinal(...)
        // se tu dong thuc hien RSA decrypt va bo padding de tra ve AES key 16 byte.
        if (privateKey instanceof RSAPrivateKey) {
            RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) privateKey;
            BigInteger n = rsaPrivateKey.getModulus();
            BigInteger d = rsaPrivateKey.getPrivateExponent();
            BigInteger c = new BigInteger(1, encryptedKey);
            BigInteger rawM = c.modPow(d, n);
            int rsaBlockSize = (n.bitLength() + 7) / 8;
            byte[] rawMBlock = toFixedLength(rawM, rsaBlockSize);

            System.out.println("----- RSA PARAMETERS / THUAT TOAN -----");
            System.out.println("Vi du cu the trong lan chay nay:");
            System.out.println("n = modulus RSA, dung chung trong public key va private key.");
            System.out.println("n bit length: " + n.bitLength());
            System.out.println("n hex: " + n.toString(16).toUpperCase());
            System.out.println("n decimal rut gon: " + shortDecimal(n));

            if (privateKey instanceof RSAPrivateCrtKey) {
                RSAPrivateCrtKey crtKey = (RSAPrivateCrtKey) privateKey;
                BigInteger e = crtKey.getPublicExponent();
                System.out.println("e = public exponent lay tu cap khoa RSA.");
                System.out.println("e hex: " + e.toString(16).toUpperCase());
                System.out.println("e decimal: " + e);
                System.out.println("PUBLIC KEY = (n, e)");
                System.out.println("Sender da dung PUBLIC KEY de tinh: c = m^e mod n.");
            } else {
                System.out.println("Khong doc duoc e tu private.key nay, nhung public.key ve mat toan hoc la cap (n, e).");
            }

            System.out.println("d = private exponent trong private.key.");
            System.out.println("d hex: " + d.toString(16).toUpperCase());
            System.out.println("d decimal rut gon: " + shortDecimal(d));
            System.out.println("PRIVATE KEY = (n, d)");
            System.out.println("c = ban ma RSA doc tu file key.rsa.");
            System.out.println("c hex: " + c.toString(16).toUpperCase());
            System.out.println("c decimal rut gon: " + shortDecimal(c));
            System.out.println("Receiver tinh: m_padded = c^d mod n.");
            System.out.println("m_padded hex: " + bytesToHex(rawMBlock));
            System.out.println("m_padded decimal rut gon: " + shortDecimal(rawM));
            System.out.println("m_padded co dang PKCS#1: 00 02 [cac byte padding ngau nhien] 00 [AES key].");
            System.out.println("AES key nam sau byte 00 phan cach cuoi cung trong m_padded.");
            System.out.println("AES key tach thu cong tu m_padded hex: " + bytesToHex(extractPkcs1Data(rawMBlock)));
            System.out.println("AES key tach thu cong tu m_padded text: " + new String(extractPkcs1Data(rawMBlock), java.nio.charset.StandardCharsets.UTF_8));
            System.out.println("cipher.doFinal thuc hien c^d mod n va tu dong bo padding de tra ve AES key.");
            System.out.println("----------------------------------------");
        }

        // Tao bo giai ma RSA.
        Cipher cipher = Cipher.getInstance("RSA");

        // Khoi tao RSA o che do giai ma, dung private.key cua Receiver.
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        // Giai ma key.rsa de lay lai khoa AES KB ban dau.
        byte[] aesKeyBytes = cipher.doFinal(encryptedKey);

        System.out.println("Giai ma ra AES key bytes length: " + aesKeyBytes.length);
        System.out.println("Giai ma ra AES key bytes hex: " + bytesToHex(aesKeyBytes));
        System.out.println("Giai ma ra AES key text: " + new String(aesKeyBytes, java.nio.charset.StandardCharsets.UTF_8));
        System.out.println("===================================================");

        return aesKeyBytes;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (byte value : bytes) {
            builder.append(String.format("%02X ", value));
        }
        return builder.toString().trim();
    }

    private byte[] toFixedLength(BigInteger value, int length) {
        byte[] source = value.toByteArray();
        byte[] result = new byte[length];

        int copyLength = Math.min(source.length, length);
        int sourceStart = source.length - copyLength;
        int resultStart = length - copyLength;
        System.arraycopy(source, sourceStart, result, resultStart, copyLength);

        return result;
    }

    private byte[] extractPkcs1Data(byte[] rawBlock) {
        if (rawBlock.length < 3 || rawBlock[0] != 0x00 || rawBlock[1] != 0x02) {
            return new byte[0];
        }

        int separatorIndex = -1;
        for (int i = 2; i < rawBlock.length; i++) {
            if (rawBlock[i] == 0x00) {
                separatorIndex = i;
                break;
            }
        }

        if (separatorIndex < 0 || separatorIndex == rawBlock.length - 1) {
            return new byte[0];
        }

        byte[] data = new byte[rawBlock.length - separatorIndex - 1];
        System.arraycopy(rawBlock, separatorIndex + 1, data, 0, data.length);
        return data;
    }

    private String shortDecimal(BigInteger value) {
        String decimal = value.toString();
        if (decimal.length() <= 80) {
            return decimal;
        }
        return decimal.substring(0, 40) + "..." + decimal.substring(decimal.length() - 40)
                + " (" + decimal.length() + " chu so)";
    }
}
