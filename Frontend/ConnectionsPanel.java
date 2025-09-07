import javax.swing.*;
import java.awt.*;

public class ConnectionsPanel extends JPanel {
    public ConnectionsPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        DefaultListModel<String> deviceListModel = new DefaultListModel<>();
        deviceListModel.addElement("Rescue Device 1");
        deviceListModel.addElement("Medic Team Alpha");
        deviceListModel.addElement("Volunteer-Phone-23");
        deviceListModel.addElement("Nearby SOS Beacon");
        JList<String> deviceList = new JList<>(deviceListModel);
        deviceList.setFont(new Font("SansSerif", Font.PLAIN, 16));
        deviceList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deviceList.setBorder(BorderFactory.createLineBorder(new Color(0xE3F2FD), 1, true));
        deviceList.setBackground(new Color(0xF8FAFF));
        deviceList.setFixedCellHeight(38);
        JScrollPane listScroll = new JScrollPane(deviceList);
        listScroll.setPreferredSize(new Dimension(0, 180));
        listScroll.setBorder(BorderFactory.createEmptyBorder());
        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.X_AXIS));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        JButton connectBtn = createFooterButton("\u2714", "Connect");
        JButton refreshBtn = createFooterButton("\u21BB", "Refresh Devices");
        connectBtn.setPreferredSize(new Dimension(140, 38));
        refreshBtn.setPreferredSize(new Dimension(180, 38));
        btnPanel.add(connectBtn);
        btnPanel.add(Box.createHorizontalStrut(18));
        btnPanel.add(refreshBtn);
        btnPanel.add(Box.createHorizontalGlue());
        add(new JLabel("Nearby Devices:"), BorderLayout.NORTH);
        add(listScroll, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }
    private JButton createFooterButton(String icon, String text) {
        JButton btn = new JButton(icon + " " + text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 16));
        btn.setForeground(new Color(0x1565C0));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(new Color(0x90CAF9), 2, true));
        btn.setUI(new RoundedButtonUI());
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(0xE3F2FD));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
        return btn;
    }
}
