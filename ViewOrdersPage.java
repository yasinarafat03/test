import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.io.File;

public class ViewOrdersPage extends JFrame {
    private final OrderManager orderManager;
    private int currentPage = 1;
    private final int pageSize = 5; // show 5 orders per page
    private JPanel listPanel;
    private JLabel pageLabel;

    public ViewOrdersPage(OrderManager om) {
        this.orderManager = om;

        setTitle("My Orders");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(60, 0, 120)); // deep purple background
        setContentPane(root);

        JLabel title = new JLabel("Order History", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        root.add(title, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        footer.setOpaque(false);

        JButton prev = new JButton("Prev");
        JButton next = new JButton("Next");
        pageLabel = new JLabel();
        pageLabel.setForeground(Color.WHITE);

        prev.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                reload();
            }
        });
        next.addActionListener(e -> {
            int totalPages = (int) Math.ceil((double) orderManager.all().size() / pageSize);
            if (currentPage < totalPages) {
                currentPage++;
                reload();
            }
        });

        footer.add(prev);
        footer.add(pageLabel);
        footer.add(next);
        root.add(footer, BorderLayout.SOUTH);

        reload();
    }

    private void reload() {
        listPanel.removeAll();
        List<Order> orders = orderManager.all();

        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, orders.size());
        for (int i = start; i < end; i++) {
            listPanel.add(orderCard(orders.get(i)));
            listPanel.add(Box.createVerticalStrut(12));
        }

        int totalPages = (int) Math.ceil((double) orders.size() / pageSize);
        pageLabel.setText("Page " + currentPage + " of " + Math.max(totalPages, 1));

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel orderCard(Order o) {
        JPanel card = new JPanel(new BorderLayout(10, 10)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(200, 200, 200));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 🔹 Left: product image
        JLabel imgLbl;
        String path = o.getImagePath();
        if (path != null && !path.isBlank() && new File(path).exists()) {
            ImageIcon raw = new ImageIcon(path);
            Image scaled = raw.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            imgLbl = new JLabel(new ImageIcon(scaled));
        } else {
            imgLbl = new JLabel("🛍", SwingConstants.CENTER);
            imgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        }
        imgLbl.setPreferredSize(new Dimension(60, 60));
        card.add(imgLbl, BorderLayout.WEST);

        // 🔹 Middle: product + user + status
        JPanel mid = new JPanel(new GridLayout(0, 1, 4, 4));
        mid.setOpaque(false);
        JLabel nameLbl = new JLabel(o.getProductName());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel userLbl = new JLabel("By: " + o.getUsername());
        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JLabel statusLbl = new JLabel("Status: " + o.getStatus());
        statusLbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        statusLbl.setForeground(new Color(100, 100, 255));

        mid.add(nameLbl);
        mid.add(userLbl);
        mid.add(statusLbl);
        card.add(mid, BorderLayout.CENTER);

        // 🔹 Right: price + qty
        JPanel right = new JPanel(new GridLayout(0, 1));
        right.setOpaque(false);
        JLabel qtyLbl = new JLabel("Qty: " + o.getQuantity(), SwingConstants.RIGHT);
        JLabel priceLbl = new JLabel("৳" + o.getTotalPrice(), SwingConstants.RIGHT);
        qtyLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        right.add(qtyLbl);
        right.add(priceLbl);
        card.add(right, BorderLayout.EAST);

        return card;
    }
}
