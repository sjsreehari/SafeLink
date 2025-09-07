import javax.swing.*;
import java.awt.*;

public class MainFrontend extends JFrame {
    
    private JPanel headerPanel;
    private JTabbedPane contentTabbedPane;
    private JPanel statusPanel;
    private JPanel footerPanel;

    public MainFrontend() {
        
        setTitle("SOS Rescue Link");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);
        setContentPane(new GradientPanel());
        setLayout(new BorderLayout());

        headerPanel = createHeaderPanel();
        contentTabbedPane = createContentTabbedPane();
        statusPanel = createStatusPanel();
        footerPanel = createFooterPanel();
        headerPanel.setPreferredSize(new Dimension(900, 90));
        statusPanel.setPreferredSize(new Dimension(900, 38));
        footerPanel.setPreferredSize(new Dimension(900, 60));
        add(headerPanel, BorderLayout.NORTH);
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BorderLayout());
        centerPanel.add(contentTabbedPane, BorderLayout.CENTER);
        centerPanel.add(statusPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
        setFontRecursively(this, new Font("SansSerif", Font.PLAIN, 16));
    }
    private void setFontRecursively(Component comp, Font font) {
        comp.setFont(font);
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                setFontRecursively(child, font);
            }
        }
    }
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 32, 18, 32));
        JPanel logoCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xD32F2F));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setFont(new Font("SansSerif", Font.BOLD, 38));
                FontMetrics fm = g2.getFontMetrics();
                String icon = "\u26A0";
                int textWidth = fm.stringWidth(icon);
                int textHeight = fm.getAscent();
                g2.setColor(Color.WHITE);
                g2.drawString(icon, (getWidth() - textWidth) / 2, (getHeight() + textHeight) / 2 - 6);
            }
        };
        logoCircle.setPreferredSize(new Dimension(54, 54));
        logoCircle.setMaximumSize(new Dimension(54, 54));
        logoCircle.setMinimumSize(new Dimension(54, 54));
        logoCircle.setOpaque(false);
        JLabel title = new JLabel("SOS Rescue Link");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(0x1565C0));
        title.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));
        panel.add(logoCircle);
        panel.add(Box.createHorizontalStrut(18));
        panel.add(title);
        panel.add(Box.createHorizontalGlue());
        return panel;
    }
    private JTabbedPane createContentTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setOpaque(false);
        SOSPanel sosPanel = new SOSPanel(this);
        ChatPanel chatPanel = new ChatPanel();
        ConnectionsPanel connPanel = new ConnectionsPanel();
        tabbedPane.addTab("SOS", sosPanel);
        tabbedPane.addTab("Chat", chatPanel);
        tabbedPane.addTab("Connections", connPanel);
        return tabbedPane;
    }
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 24, 4, 24));
        JLabel statusIcon = new JLabel("\u25CF");
        statusIcon.setFont(new Font("SansSerif", Font.BOLD, 18));
        statusIcon.setForeground(new Color(0xD32F2F));
        JLabel statusText = new JLabel(" Not Connected");
        statusText.setFont(new Font("SansSerif", Font.PLAIN, 16));
        statusText.setForeground(new Color(0x444444));
        JLabel batteryIcon = new JLabel("\uD83D\uDD0B");
        batteryIcon.setFont(new Font("SansSerif", Font.PLAIN, 18));
        batteryIcon.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));
        JLabel signalIcon = new JLabel("\uD83D\uDCF6");
        signalIcon.setFont(new Font("SansSerif", Font.PLAIN, 18));
        signalIcon.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        panel.add(statusIcon);
        panel.add(statusText);
        panel.add(Box.createHorizontalGlue());
        panel.add(batteryIcon);
        panel.add(signalIcon);
        return panel;
    }
    private JPanel createFooterPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 32, 10, 32));
        JButton settingsBtn = createFooterButton("\u2699", "Settings");
        JButton helpBtn = createFooterButton("\u2753", "Help");
        JButton exitBtn = createFooterButton("\u274C", "Exit");
        exitBtn.addActionListener(e -> System.exit(0));
        panel.add(settingsBtn);
        panel.add(Box.createHorizontalStrut(18));
        panel.add(helpBtn);
        panel.add(Box.createHorizontalGlue());
        panel.add(exitBtn);
        return panel;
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
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> {
            MainFrontend app = new MainFrontend();
            app.setVisible(true);
        });
    }
}
