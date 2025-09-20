import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DeleteProductPage extends JFrame {
    private final ProductDatabase db;
    private final JPanel listPanel;

    public DeleteProductPage(ProductDatabase db) {
        this.db = db;

        setTitle("Delete Products");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Root panel
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        // Title
        JLabel title = new JLabel("Current Products", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 0));
        root.add(title, BorderLayout.NORTH);

        // Grid panel for products
        listPanel = new JPanel(new GridLayout(0, 3, 20, 20)); // 3 columns
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        root.add(scroll, BorderLayout.CENTER);

        refreshList();
    }

    /** Refresh product cards */
    private void refreshList() {
        listPanel.removeAll();

        List<Product> products = db.all();
        for (Product p : products) {
            JPanel card = new RoundedPanel(20, Color.WHITE);
            card.setLayout(new BorderLayout());

            // Product image
            JLabel imgLbl;
            if (p.getImagePath() != null) {
                String imgFile = p.getName().toLowerCase().replaceAll("\\s+","")+".jpg";
                ImageIcon icon = new ImageIcon(imgFile);
                Image scaled = icon.getImage().getScaledInstance(240,160,Image.SCALE_SMOOTH);
                // JLabel pic = new JLabel(new ImageIcon(scaled), JLabel.CENTER);
                // pic.setPreferredSize(new Dimension(240,160));
                imgLbl = new JLabel(new ImageIcon(scaled), JLabel.CENTER);
            } else {
                imgLbl = new JLabel("No Image", SwingConstants.CENTER);
                imgLbl.setPreferredSize(new Dimension(250, 160));
            }
            card.add(imgLbl, BorderLayout.NORTH);

            // Info section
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

            info.add(nameLbl);
            info.add(Box.createVerticalStrut(5));
            info.add(priceLbl);
            info.add(stockLbl);

            card.add(info, BorderLayout.CENTER);

            // Delete button
            JButton delBtn = new JButton("Delete");
            delBtn.setBackground(new Color(220, 53, 69));
            delBtn.setForeground(Color.WHITE);
            delBtn.setFocusPainted(false);
            delBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            delBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            delBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete " + p.getName() + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    db.deleteByName(p.getName());
                    refreshList();
                }
            });

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setOpaque(false);
            btnPanel.add(delBtn);
            card.add(btnPanel, BorderLayout.SOUTH);

            listPanel.add(card);
        }

        listPanel.revalidate();
        listPanel.repaint();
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
            new DeleteProductPage(db).setVisible(true);
        });
    }
}
