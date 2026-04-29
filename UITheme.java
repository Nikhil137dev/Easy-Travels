import java.awt.*;
import javax.swing.*;

public class UITheme {

    public static Color bgTop = new Color(102, 126, 234);
    public static Color bgBottom = new Color(118, 75, 162);

    public static Color bg = new Color(175, 150, 200);      
    public static Color sidebar = new Color(145, 152, 154);     

    public static Color card = new Color(255, 255, 255);
    public static Color button = new Color(255, 159, 67);
    public static Color hover = new Color(255, 127, 80);
    public static Color accent = new Color(0, 210, 255);
    public static Color text = new Color(33, 37, 41);
    public static Color lightText = Color.WHITE;

    public static JPanel createGradientPanel() {
        return new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, bgTop,
                        0, getHeight(), bgBottom
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

    public static void styleFrame(JFrame f){
        JPanel panel = createGradientPanel();
        panel.setLayout(f.getLayout());
        f.setContentPane(panel);
    }

    public static void styleButton(JButton b){
        b.setBackground(button);
        b.setForeground(lightText);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }
}