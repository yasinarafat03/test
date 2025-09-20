import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

public final class Bg {
    public enum Kind { LOGIN, CUSTOMER, ADMIN }

    // Update only the CUSTOMER image as requested:
    public static String LOGIN_IMAGE    = "bg_login.jpg";            // (your login image)
    public static String CUSTOMER_IMAGE = "CustomerBackground.jpg";  // <-- your attached image
    public static String ADMIN_IMAGE    = "bg_admin.jpg";            // (your admin image)

    private static final Map<Kind, BufferedImage> CACHE = new EnumMap<>(Kind.class);

    private Bg() {}

    /** Set background on a JFrame and return the content panel to add your UI into. */
    public static JPanel set(JFrame frame, Kind kind) {
        JPanel p = panel(kind);
        frame.setContentPane(p);
        return p;
    }

    /** Create a background panel for dialogs or nested containers. */
    public static JPanel panel(Kind kind) {
        return new ImagePanel(load(kind));
    }

    private static BufferedImage load(Kind kind) {
        if (CACHE.containsKey(kind)) return CACHE.get(kind);
        String path = switch (kind) {
            case LOGIN    -> LOGIN_IMAGE;
            case CUSTOMER -> CUSTOMER_IMAGE;
            case ADMIN    -> ADMIN_IMAGE;
        };
        BufferedImage img = null;
        try { img = ImageIO.read(new File(path)); } catch (Exception ignored) {}
        if (img == null) {
            img = new BufferedImage(16, 9, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setPaint(new GradientPaint(0,0,new Color(30,34,45),0,9,new Color(18,22,32)));
            g.fillRect(0,0,16,9);
            g.dispose();
        }
        CACHE.put(kind, img);
        return img;
    }

    /** Cover-fit painter (fills window, preserves aspect, centered). */
    private static class ImagePanel extends JPanel {
        private final BufferedImage img;
        ImagePanel(BufferedImage img) { super(new BorderLayout()); this.img = img; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (img == null) return;
            int pw = getWidth(), ph = getHeight();
            int iw = img.getWidth(), ih = img.getHeight();
            double s = Math.max(pw/(double)iw, ph/(double)ih);
            int sw = (int)Math.round(iw*s), sh = (int)Math.round(ih*s);
            int x = (pw - sw)/2, y = (ph - sh)/2;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, x, y, sw, sh, null);
            g2.dispose();
        }
    }
}
