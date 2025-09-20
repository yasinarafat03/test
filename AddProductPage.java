import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AddProductPage extends JFrame {
    private final ProductDatabase db;
    private final JPanel listPanel;

    public AddProductPage(ProductDatabase db) {
        this.db = db;

        setTitle("Manage Products");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        JLabel title = new JLabel("Products", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 0));
        root.add(title, BorderLayout.NORTH);

        listPanel = new JPanel(new GridLayout(0, 3, 20, 20)); // 3 columns grid
        listPanel.setOpaque(false);

        JScrollPane sp = new JScrollPane(listPanel);
        sp.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        root.add(sp, BorderLayout.CENTER);

        JButton addBtn = new JButton("Add Product");
        styleGradientBtn(addBtn, new Color(219,39,119), new Color(124,58,237));
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        addBtn.addActionListener(e -> openForm(null));
        root.add(addBtn, BorderLayout.SOUTH);

        refresh();
    }

    private void refresh() {
        listPanel.removeAll();
        List<Product> products = db.all();

        for (Product p : products) {
            JPanel card = new RoundedPanel(20, Color.WHITE);
            card.setLayout(new BorderLayout());

            // ===== Product image (same style as CustomerDashboard) =====
            JLabel imgLbl;
            try {
                String imgFile = p.getName().toLowerCase().replaceAll("\\s+", "") + ".jpg";
                ImageIcon icon = new ImageIcon(imgFile);
                Image img = icon.getImage().getScaledInstance(250, 160, Image.SCALE_SMOOTH);
                imgLbl = new JLabel(new ImageIcon(img));
            } catch (Exception ex) {
                imgLbl = new JLabel("No Image", SwingConstants.CENTER);
                imgLbl.setPreferredSize(new Dimension(250, 160));
            }
            card.add(imgLbl, BorderLayout.NORTH);

            // ===== Info section =====
            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            info.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            JLabel nameLbl = new JLabel(p.getName());
            nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
            nameLbl.setForeground(new Color(20, 20, 20));

            JLabel priceLbl = new JLabel("$" + p.getPrice());
            priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
            priceLbl.setForeground(new Color(0, 160, 0));

            JLabel stockLbl = new JLabel("Stock: " + p.getStock());
            stockLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            stockLbl.setForeground(new Color(120, 120, 120));

            JLabel genderLbl = new JLabel("(" + p.getGender() + ")");
            genderLbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            genderLbl.setForeground(new Color(90, 90, 90));

            info.add(nameLbl);
            info.add(Box.createVerticalStrut(5));
            info.add(priceLbl);
            info.add(stockLbl);
            info.add(genderLbl);

            card.add(info, BorderLayout.CENTER);

            // ===== Edit button =====
            JButton editBtn = new JButton("Edit");
            styleGradientBtn(editBtn, new Color(59,130,246), new Color(37,99,235));
            editBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            editBtn.addActionListener(e -> openForm(p));

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setOpaque(false);
            btnPanel.add(editBtn);
            card.add(btnPanel, BorderLayout.SOUTH);

            listPanel.add(card);
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private void openForm(Product existing) {
        ProductFormDialog dlg = new ProductFormDialog(this, db, existing, this::refresh);
        dlg.setVisible(true);
    }

    private void styleGradientBtn(JButton b, Color c1, Color c2) {
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, c1, b.getWidth(), b.getHeight(), c2));
                g2.fillRoundRect(0, 0, b.getWidth(), b.getHeight(), 15, 15);
                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    // Rounded card panel class
    static class RoundedPanel extends JPanel {
        private final int cornerRadius;
        private final Color backgroundColor;

        public RoundedPanel(int radius, Color bgColor) {
            super();
            this.cornerRadius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dimension arcs = new Dimension(cornerRadius, cornerRadius);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, arcs.width, arcs.height);
        }
    }

    // Test main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProductDatabase db = new ProductDatabase();
            new AddProductPage(db).setVisible(true);
        });
    }
}
