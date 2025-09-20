
// SearchProductPage.java — search bar + pretty result cards (no menu link; opened from Admin header)
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class SearchProductPage extends JFrame {
    private final ProductDatabase db;
    private final JPanel results = new JPanel(new GridLayout(0, 1, 10, 10));

    public SearchProductPage(ProductDatabase db, String initialQuery) {
        this.db = db;

        setTitle("Search Products");
        setSize(680, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, new Color(248, 251, 255), 0, h, new Color(224, 234, 247)));
                g2.fillRect(0, 0, w, h);
            }
        };
        setContentPane(root);

        // Top search bar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setOpaque(false);
        JTextField q = new JTextField(28);
        if (initialQuery != null)
            q.setText(initialQuery);
        JButton go = new JButton("Search");
        top.add(new JLabel("Search:"));
        top.add(q);
        top.add(go);
        root.add(top, BorderLayout.NORTH);

        // Results area (cards)
        results.setOpaque(false);
        JScrollPane sp = new JScrollPane(results);
        sp.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        root.add(sp, BorderLayout.CENTER);

        Runnable runSearch = () -> {
            results.removeAll();
            String kw = q.getText().trim().toLowerCase();
            for (Product p : db.all()) {
                if (!kw.isBlank() && !p.getName().toLowerCase().contains(kw))
                    continue;
                results.add(productCard(p));
            }
            results.revalidate();
            results.repaint();
        };
        go.addActionListener(e -> runSearch.run());
        q.addActionListener(e -> runSearch.run());

        runSearch.run(); // initial
    }

    private JPanel productCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235), 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        // ==== Product Image ====
        JLabel imgLabel;
        try {
            if (p.getImagePath() != null && !p.getImagePath().isBlank()) {
                String imgFile = p.getName().toLowerCase().replaceAll("\\s+", "") + ".jpg";
                ImageIcon icon = new ImageIcon(imgFile);
                Image scaled = icon.getImage().getScaledInstance(250, 200, Image.SCALE_SMOOTH);
                imgLabel = new JLabel(new ImageIcon(scaled), JLabel.CENTER);
                // // Build a full path in the project root
                // File file = new File(System.getProperty("user.dir"), p.getImagePath());

                // if (file.exists()) {
                // BufferedImage img = ImageIO.read(file);
                // if (img != null) {
                // Image scaled = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                // imgLabel = new JLabel(new ImageIcon(scaled));
                // } else {
                // imgLabel = new JLabel("No Image", SwingConstants.CENTER);
                // }
                // } else {
                // imgLabel = new JLabel("No Image", SwingConstants.CENTER);
                // }
            } else {
                imgLabel = new JLabel("No Image", SwingConstants.CENTER);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            imgLabel = new JLabel("No Image", SwingConstants.CENTER);
        }
        imgLabel.setPreferredSize(new Dimension(300, 200));
        card.add(imgLabel, BorderLayout.WEST);

        // ==== Product Info ====
        JLabel title = new JLabel("<html><b>" + p.getName() + "</b> — " + p.getPrice() + "৳</html>");
        JLabel meta = new JLabel("Gender: " + p.getGender() + "   |   Stock: " + p.getStock());
        meta.setForeground(new Color(80, 90, 110));

        JPanel left = new JPanel(new GridLayout(0, 1, 2, 2));
        left.setOpaque(false);
        left.add(title);
        left.add(meta);

        // ==== Action Buttons ===
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);

        card.add(left, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);

        return card;
    }
}
