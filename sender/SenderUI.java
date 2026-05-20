package sender;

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

public class SenderUI extends JFrame {
    private final JTextField selectedFileField = new JTextField();
    private final JTextArea inputTextArea = new JTextArea(5, 30);
    private final JTextField aesKeyField = new JTextField();
    private final JTextField publicKeyField = new JTextField();
    private final JTextArea logArea = new JTextArea(10, 40);

    private File selectedFile;
    private File publicKeyFile;
    private final SenderController controller = new SenderController();

    public SenderUI() {
        setTitle("Sender - Hybrid AES RSA");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 560);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        selectedFileField.setEditable(false);
        publicKeyField.setEditable(false);
        logArea.setEditable(false);

        JButton chooseFileButton = new JButton("Chon file upload");
        chooseFileButton.addActionListener(e -> chooseInputFile());

        JButton choosePublicKeyButton = new JButton("Chon public.key");
        choosePublicKeyButton.addActionListener(e -> choosePublicKey());

        JButton encryptButton = new JButton("Encrypt");
        encryptButton.addActionListener(e -> encrypt());

        addRow(formPanel, gbc, 0, new JLabel("File can ma hoa:"), selectedFileField, chooseFileButton);
        addTextAreaRow(formPanel, gbc, 1, new JLabel("Text neu khong chon file:"), new JScrollPane(inputTextArea));
        addRow(formPanel, gbc, 2, new JLabel("AES key 16 ky tu:"), aesKeyField, null);
        addRow(formPanel, gbc, 3, new JLabel("Public key:"), publicKeyField, choosePublicKeyButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        formPanel.add(encryptButton, gbc);

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);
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
        if (button != null) {
            panel.add(button, gbc);
        } else {
            panel.add(new JLabel(""), gbc);
        }
    }

    private void addTextAreaRow(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JScrollPane scrollPane) {
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.gridx = 0;
        panel.add(label, gbc);

        gbc.weightx = 1;
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(scrollPane, gbc);
        gbc.gridwidth = 1;
    }

    private void chooseInputFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            selectedFileField.setText(selectedFile.getAbsolutePath());
            log("Da chon file: " + selectedFile.getName());
        }
    }

    private void choosePublicKey() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            publicKeyFile = chooser.getSelectedFile();
            publicKeyField.setText(publicKeyFile.getAbsolutePath());
            log("Da chon public key: " + publicKeyFile.getName());
        }
    }

    private void encrypt() {
        try {
            log("Bat dau ma hoa...");
            String aesKey = aesKeyField.getText();
            if (selectedFile != null) {
                controller.encryptFile(selectedFile, aesKey, publicKeyFile, this::log);
            } else {
                controller.encryptText(inputTextArea.getText(), aesKey, publicKeyFile, this::log);
            }
            JOptionPane.showMessageDialog(this, "Ma hoa thanh cong. Xem thu muc output.");
        } catch (Exception ex) {
            log("Loi: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void log(String message) {
        logArea.append(message + System.lineSeparator());
    }

    public static void showUI() {
        SwingUtilities.invokeLater(() -> new SenderUI().setVisible(true));
    }
}
