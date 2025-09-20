import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public final class UI {
    private UI() {}

    /** Transparent panel with a soft outline (no white fill). */
    public static JPanel transparentCard(int padding) {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override public boolean isOpaque() { return false; }
        };
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255,255,255,110), 1, true),
                BorderFactory.createEmptyBorder(padding,padding,padding,padding)
        ));
        return p;
    }

    public static JButton primary(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0,165,90));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    public static JLabel h1(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
        l.setForeground(Color.WHITE);
        return l;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(230,235,245));
        return l;
    }
}

