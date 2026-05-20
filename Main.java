import receiver.ReceiverUI;
import sender.SenderUI;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showLauncher);
    }

    private static void showLauncher() {
        JFrame frame = new JFrame("Hybrid AES RSA Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(360, 140);
        frame.setLocationRelativeTo(null);

        JButton senderButton = new JButton("Open Sender");
        senderButton.addActionListener(e -> SenderUI.showUI());

        JButton receiverButton = new JButton("Open Receiver");
        receiverButton.addActionListener(e -> ReceiverUI.showUI());

        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 12));
        panel.add(senderButton);
        panel.add(receiverButton);

        frame.add(panel);
        frame.setVisible(true);
    }
}
