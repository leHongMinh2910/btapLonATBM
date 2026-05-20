////////////////////////////////////////////////////
// nguoi3 - Giai ma file bang AES va lam giao dien Receiver
////////////////////////////////////////////////////
package receiver;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;

public class ReceiverUI extends JFrame {
    private final JTextField encryptedFileField = new JTextField();
    private final JTextField encryptedKeyField = new JTextField();
    private final JTextField privateKeyField = new JTextField();
    private final JTextField ivField = new JTextField();
    private final JTextArea logArea = new JTextArea(10, 40);
    private final JTextArea resultTextArea = new JTextArea(6, 40);

    private File encryptedFile;
    private File encryptedKeyFile;
    private File privateKeyFile;
    private File ivFile;

    private final ReceiverController controller = new ReceiverController();

    public ReceiverUI() {
        setTitle("Receiver - Hybrid AES RSA");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(820, 620);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        encryptedFileField.setEditable(false);
        encryptedKeyField.setEditable(false);
        privateKeyField.setEditable(false);
        ivField.setEditable(false);
        logArea.setEditable(false);
        resultTextArea.setEditable(false);

        JButton generateKeyButton = new JButton("Generate RSA Key");
        generateKeyButton.addActionListener(e -> generateKeys());

        JButton chooseEncryptedFileButton = new JButton("Chon mahoa.aes");
        chooseEncryptedFileButton.addActionListener(e -> chooseFile("Chon mahoa.aes", file -> {
            encryptedFile = file;
            encryptedFileField.setText(file.getAbsolutePath());
        }));

        JButton chooseEncryptedKeyButton = new JButton("Chon key.rsa");
        chooseEncryptedKeyButton.addActionListener(e -> chooseFile("Chon key.rsa", file -> {
            encryptedKeyFile = file;
            encryptedKeyField.setText(file.getAbsolutePath());
        }));

        JButton choosePrivateKeyButton = new JButton("Chon private.key");
        choosePrivateKeyButton.addActionListener(e -> chooseFile("Chon private.key", file -> {
            privateKeyFile = file;
            privateKeyField.setText(file.getAbsolutePath());
        }));

        JButton chooseIvButton = new JButton("Chon iv.bin");
        chooseIvButton.addActionListener(e -> chooseFile("Chon iv.bin", file -> {
            ivFile = file;
            ivField.setText(file.getAbsolutePath());
        }));

        JButton decryptButton = new JButton("Decrypt");
        decryptButton.addActionListener(e -> decrypt());

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        formPanel.add(generateKeyButton, gbc);

        addRow(formPanel, gbc, 1, new JLabel("File ma hoa:"), encryptedFileField, chooseEncryptedFileButton);
        addRow(formPanel, gbc, 2, new JLabel("Khoa AES da ma hoa:"), encryptedKeyField, chooseEncryptedKeyButton);
        addRow(formPanel, gbc, 3, new JLabel("Private key:"), privateKeyField, choosePrivateKeyButton);
        addRow(formPanel, gbc, 4, new JLabel("IV:"), ivField, chooseIvButton);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        formPanel.add(decryptButton, gbc);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        centerPanel.add(new JScrollPane(resultTextArea), BorderLayout.SOUTH);

        add(formPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JTextField field, JButton button) {
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.gridx = 0;
        panel.add(label, gbc);

        gbc.weightx = 1;
        gbc.gridx = 1;
        panel.add(field, gbc);

        gbc.weightx = 0;
        gbc.gridx = 2;
        panel.add(button, gbc);
    }

    private void generateKeys() {
        try {
            controller.generateRSAKeys(this::log);
            JOptionPane.showMessageDialog(this, "Da tao public.key va private.key trong thu muc output.");
        } catch (Exception ex) {
            log("Loi: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void decrypt() {
        try {
            resultTextArea.setText("");
            log("Bat dau giai ma...");
            ReceiverController.DecryptResult result = controller.decrypt(
                    encryptedFile,
                    encryptedKeyFile,
                    privateKeyFile,
                    ivFile,
                    this::log
            );

            if (result.isText()) {
                resultTextArea.setText(result.getTextValue());
                log("Text da duoc hien thi o vung ket qua.");
            } else {
                resultTextArea.setText("File goc: " + result.getOriginalFileName()
                        + System.lineSeparator()
                        + "Da luu tai: " + result.getOutputFile().getPath());
            }

            JOptionPane.showMessageDialog(this, "Giai ma thanh cong.");
        } catch (Exception ex) {
            log("Loi: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chooseFile(String title, FileConsumer consumer) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            consumer.accept(file);
            log("Da chon: " + file.getName());
        }
    }

    private void log(String message) {
        logArea.append(message + System.lineSeparator());
    }

    public static void showUI() {
        SwingUtilities.invokeLater(() -> new ReceiverUI().setVisible(true));
    }

    private interface FileConsumer {
        void accept(File file);
    }
}
