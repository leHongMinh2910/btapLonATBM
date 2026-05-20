package sender;

import receiver.KeyManager;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PublicKey;

public class SenderController {
    private static final String MAGIC = "HYBRID_AES_RSA_DEMO";
    private static final String TYPE_TEXT = "TEXT";
    private static final String TYPE_FILE = "FILE";

    private final File outputDir = new File("output");

    public void encryptText(String text, String aesKey, File publicKeyFile, LogCallback log) throws Exception {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap text hoac chon file.");
        }

        byte[] payload = createPayload(TYPE_TEXT, "message.txt", text.getBytes(StandardCharsets.UTF_8));
        encryptPayload(payload, aesKey, publicKeyFile, log);
    }

    public void encryptFile(File inputFile, String aesKey, File publicKeyFile, LogCallback log) throws Exception {
        if (inputFile == null || !inputFile.isFile()) {
            throw new IllegalArgumentException("File can ma hoa khong hop le.");
        }

        log.log("Dang doc file: " + inputFile.getName());
        byte[] fileBytes = Files.readAllBytes(inputFile.toPath());
        byte[] payload = createPayload(TYPE_FILE, inputFile.getName(), fileBytes);
        encryptPayload(payload, aesKey, publicKeyFile, log);
    }

    private void encryptPayload(byte[] payload, String aesKey, File publicKeyFile, LogCallback log) throws Exception {
        if (publicKeyFile == null || !publicKeyFile.isFile()) {
            throw new IllegalArgumentException("Vui long chon public.key hop le.");
        }

        byte[] aesKeyBytes = aesKey.getBytes(StandardCharsets.UTF_8);
        AESUtil.validateAESKey(aesKeyBytes);

        ensureOutputDir();

        log.log("Dang doc public key RSA...");
        System.out.println("Sender nhan public.key tu file: " + publicKeyFile.getPath());
        PublicKey publicKey = KeyManager.loadPublicKey(publicKeyFile);

        log.log("Dang ma hoa du lieu bang AES/CBC/PKCS5Padding...");
        AESUtil.AESEncryptionResult result = AESUtil.encrypt(payload, aesKeyBytes);

        log.log("Dang ma hoa khoa AES bang RSA...");
        byte[] encryptedAESKey = RSAEncrypt.encryptAESKey(aesKeyBytes, publicKey);

        Path encryptedDataPath = new File(outputDir, "mahoa.aes").toPath();
        Path encryptedKeyPath = new File(outputDir, "key.rsa").toPath();
        Path ivPath = new File(outputDir, "iv.bin").toPath();

        Files.write(encryptedDataPath, result.getEncryptedData());
        Files.write(encryptedKeyPath, encryptedAESKey);
        Files.write(ivPath, result.getIv());

        log.log("Da tao: " + encryptedDataPath);
        log.log("Da tao: " + encryptedKeyPath);
        log.log("Da tao: " + ivPath);
        log.log("Hoan tat ma hoa.");
    }

    private byte[] createPayload(String type, String fileName, byte[] data) throws Exception {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);

        // Header nay giup Receiver biet du lieu goc la text hay file.
        dataOutputStream.writeUTF(MAGIC);
        dataOutputStream.writeUTF(type);
        dataOutputStream.writeUTF(fileName == null ? "" : fileName);
        dataOutputStream.writeInt(data.length);
        dataOutputStream.write(data);
        dataOutputStream.flush();

        return byteArrayOutputStream.toByteArray();
    }

    private void ensureOutputDir() throws Exception {
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IllegalStateException("Khong tao duoc thu muc output.");
        }
    }

    public interface LogCallback {
        void log(String message);
    }
}
