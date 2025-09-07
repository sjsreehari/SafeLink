import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ChatPanel extends JPanel {
    private JTextPane messagesArea;
    private JTextField inputField;

    public ChatPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        messagesArea = new JTextPane();
        messagesArea.setEditable(false);
        messagesArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        messagesArea.setBackground(new Color(0xF8FAFF));
        messagesArea.setBorder(BorderFactory.createLineBorder(new Color(0xE3F2FD), 1, true));
        JScrollPane scrollPane = new JScrollPane(messagesArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setPreferredSize(new Dimension(0, 320));
        JPanel inputPanel = new JPanel();
        inputPanel.setOpaque(false);
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.X_AXIS));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        inputField.setBorder(BorderFactory.createLineBorder(new Color(0x90CAF9), 1, true));
        inputField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JButton sendBtn = createFooterButton("\u27A4", "Send");
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        sendBtn.setPreferredSize(new Dimension(100, 38));
        sendBtn.setMaximumSize(new Dimension(120, 38));
        sendBtn.addActionListener(e -> {
            String text = inputField.getText().trim();
            if (!text.isEmpty()) {
                appendChatMessage(text, true);
                inputField.setText("");
            }
        });
        JButton receiveBtn = createFooterButton("\u25C0", "Dummy Receive");
        receiveBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        receiveBtn.setPreferredSize(new Dimension(150, 38));
        receiveBtn.setMaximumSize(new Dimension(160, 38));
        receiveBtn.addActionListener(e -> {
            appendChatMessage("Rescue team en route!", false);
        });
        inputPanel.add(inputField);
        inputPanel.add(Box.createHorizontalStrut(12));
        inputPanel.add(sendBtn);
        inputPanel.add(Box.createHorizontalStrut(12));
        inputPanel.add(receiveBtn);
        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
    }

    private void appendChatMessage(String message, boolean sent) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        String timestamp = sdf.format(new Date());
        String color = sent ? "#1976D2" : "#D32F2F";
        String bgColor = sent ? "#E3F2FD" : "#FFEBEE";
        String align = sent ? "right" : "left";
        String html = String.format(
            "<div style='text-align:%s; margin:8px 0;'>"
            + "<span style='display:inline-block; background:%s; color:%s; border-radius:12px; padding:8px 16px; font-family:SansSerif;'>%s"
            + "<span style='font-size:12px; color:#888; margin-left:12px;'>%s</span></span></div>",
            align, bgColor, color, message, timestamp
        );
        try {
            javax.swing.text.html.HTMLEditorKit kit = new javax.swing.text.html.HTMLEditorKit();
            javax.swing.text.Document doc = messagesArea.getDocument();
            if (!(messagesArea.getEditorKit() instanceof javax.swing.text.html.HTMLEditorKit)) {
                messagesArea.setEditorKit(kit);
            }
            kit.insertHTML((javax.swing.text.html.HTMLDocument) doc, doc.getLength(), html, 0, 0, null);
        } catch (Exception ex) {
            messagesArea.setText(messagesArea.getText() + "\n" + message + " (" + timestamp + ")");
        }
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
