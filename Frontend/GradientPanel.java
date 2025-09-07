import javax.swing.*;
import java.awt.*;

public class GradientPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth();
        int h = getHeight();
        GradientPaint gp = new GradientPaint(
            0, 0, new Color(0xE3F2FD),
            0, h, Color.WHITE
        );
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);
    }
}
