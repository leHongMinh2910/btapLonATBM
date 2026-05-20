////////////////////////////////////////////////////
// nguoi3 - Giai ma file bang AES va lam giao dien Receiver
////////////////////////////////////////////////////
package receiver;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ReceiverController {
    private static final String MAGIC = "HYBRID_AES_RSA_DEMO";
    private static final String TYPE_TEXT = "TEXT";
    private static final String TYPE_FILE = "FILE";

    private final File outputDir = new File("output");
    private final RSAKeyGenerator rsaKeyGenerator = new RSAKeyGenerator();
    private final RSADecrypt rsaDecrypt = new RSADecrypt();
    private final AESDecrypt aesDecrypt = new AESDecrypt();

    public void generateRSAKeys(LogCallback log) throws Exception {
        ensureOutputDir();
        log.log("Dang sinh cap khoa RSA...");
        rsaKeyGenerator.generateAndSaveKeys(outputDir);
        log.log("Da tao: " + new File(outputDir, "public.key").toPath());
        log.log("Da tao: " + new File(outputDir, "private.key").toPath());
    }

    public DecryptResult decrypt(File encryptedFile, File encryptedKeyFile, File privateKeyFile, File ivFile, LogCallback log) throws Exception {
        ensureOutputDir();

        log.log("Dang giai ma key.rsa bang private.key...");
        byte[] aesKeyBytes = rsaDecrypt.decryptAESKey(encryptedKeyFile, privateKeyFile);
        log.log("Da lay lai khoa AES 128 bit.");

        log.log("Dang giai ma mahoa.aes bang AES/CBC/PKCS5Padding...");
        byte[] plainPayload = aesDecrypt.decrypt(encryptedFile, aesKeyBytes, ivFile);

        log.log("Dang doc header du lieu goc...");
        return parsePayload(plainPayload, log);
    }

    private DecryptResult parsePayload(byte[] plainPayload, LogCallback log) throws Exception {
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(plainPayload));
        String magic = dataInputStream.readUTF();
        if (!MAGIC.equals(magic)) {
            throw new IllegalArgumentException("Payload khong dung dinh dang demo AES-RSA.");
        }

        String type = dataInputStream.readUTF();
        String originalFileName = dataInputStream.readUTF();
        int length = dataInputStream.readInt();
        if (length < 0 || length > plainPayload.length) {
            throw new IllegalArgumentException("Kich thuoc du lieu goc khong hop le.");
        }

        byte[] data = new byte[length];
        dataInputStream.readFully(data);

        if (TYPE_TEXT.equals(type)) {
            String text = new String(data, StandardCharsets.UTF_8);
            log.log("Du lieu goc la text.");
            return DecryptResult.forText(text);
        }

        if (TYPE_FILE.equals(type)) {
            File outputFile = new File(outputDir, "decrypted_file");
            Files.write(outputFile.toPath(), data);
            log.log("Du lieu goc la file: " + originalFileName);
            log.log("Da luu file phuc hoi: " + outputFile.toPath());
            return DecryptResult.forFile(outputFile, originalFileName);
        }

        throw new IllegalArgumentException("Loai du lieu khong ho tro: " + type);
    }

    private void ensureOutputDir() {
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IllegalStateException("Khong tao duoc thu muc output.");
        }
    }

    public interface LogCallback {
        void log(String message);
    }

    public static class DecryptResult {
        private final boolean text;
        private final String textValue;
        private final File outputFile;
        private final String originalFileName;

        private DecryptResult(boolean text, String textValue, File outputFile, String originalFileName) {
            this.text = text;
            this.textValue = textValue;
            this.outputFile = outputFile;
            this.originalFileName = originalFileName;
        }

        public static DecryptResult forText(String textValue) {
            return new DecryptResult(true, textValue, null, null);
        }

        public static DecryptResult forFile(File outputFile, String originalFileName) {
            return new DecryptResult(false, null, outputFile, originalFileName);
        }

        public boolean isText() {
            return text;
        }

        public String getTextValue() {
            return textValue;
        }

        public File getOutputFile() {
            return outputFile;
        }

        public String getOriginalFileName() {
            return originalFileName;
        }
    }
}
