import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SOSPanel extends JPanel {
    public SOSPanel(JFrame parent) {
        setLayout(new GridBagLayout());
        setOpaque(false);
        JButton sosButton = createSOSButton(parent);
        add(sosButton);
    }

    private JButton createSOSButton(JFrame parent) {
        JButton sosButton = new JButton("SEND SOS");
        sosButton.setFont(new Font("SansSerif", Font.BOLD, 28));
        sosButton.setForeground(Color.WHITE);
        sosButton.setBackground(new Color(0xD32F2F));
        sosButton.setFocusPainted(false);
        sosButton.setBorder(BorderFactory.createEmptyBorder(18, 48, 18, 48));
        sosButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sosButton.setContentAreaFilled(false);
        sosButton.setOpaque(true);
        sosButton.setBorder(BorderFactory.createLineBorder(new Color(0xB71C1C), 3, true));
        sosButton.setPreferredSize(new Dimension(320, 90));
        sosButton.setUI(new RoundedButtonUI());
        sosButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sosButton.setBackground(new Color(0xB71C1C));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                sosButton.setBackground(new Color(0xD32F2F));
            }
        });
        sosButton.addActionListener(e -> JOptionPane.showMessageDialog(
                parent, "SOS signal sent!", "SOS", JOptionPane.WARNING_MESSAGE));
        return sosButton;
    }
}
