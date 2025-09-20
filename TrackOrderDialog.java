import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TrackOrderDialog extends JDialog {
    public TrackOrderDialog(JFrame owner, String username, OrderManager orderManager) {
        super(owner, "Track Orders — " + username, true);
        setSize(500, 600);
        setLocationRelativeTo(owner);

        // 🔶 Root orange background
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(255, 152, 0)); // bright orange
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(root);

        JLabel title = new JLabel("My Orders", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        root.add(title, BorderLayout.NORTH);

        JPanel timeline = new JPanel();
        timeline.setLayout(new BoxLayout(timeline, BoxLayout.Y_AXIS));
        timeline.setOpaque(false); // let orange show behind

        List<Order> orders = orderManager.byUser(username);

        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No orders yet.", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            empty.setForeground(Color.WHITE);
            root.add(empty, BorderLayout.CENTER);
        } else {
            for (int i = 0; i < orders.size(); i++) {
                Order o = orders.get(i);

                // White card per order
                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 200, 120), 1, true),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)
                ));

                JLabel orderTitle = new JLabel(o.getProductName() + " (Qty " + o.getQuantity() + ")");
                orderTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
                orderTitle.setForeground(new Color(60, 60, 80));
                card.add(orderTitle);
                card.add(Box.createVerticalStrut(8));

                Order.Status[] allStatuses = Order.Status.values();

                for (Order.Status st : allStatuses) {
                    JPanel item = new JPanel(new BorderLayout());
                    item.setOpaque(false);
                    item.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                    JPanel left = new JPanel() {
                        @Override
                        protected void paintComponent(Graphics g) {
                            super.paintComponent(g);
                            Graphics2D g2 = (Graphics2D) g;
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                            if (st.ordinal() <= o.getStatus().ordinal()) {
                                g2.setColor(new Color(255, 152, 0)); // orange for done
                            } else {
                                g2.setColor(new Color(200, 200, 200)); // grey pending
                            }
                            g2.fillOval(15, 0, 16, 16);

                            if (st != Order.Status.DELIVERED) {
                                g2.setColor(new Color(200, 200, 200));
                                g2.fillRect(22, 16, 2, 40);
                            }
                        }
                    };
                    left.setPreferredSize(new Dimension(50, 40));
                    left.setOpaque(false);

                    JLabel lbl = new JLabel(st.name());
                    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    lbl.setForeground(st.ordinal() <= o.getStatus().ordinal()
                            ? new Color(255, 152, 0)
                            : new Color(120, 120, 120));

                    item.add(left, BorderLayout.WEST);
                    item.add(lbl, BorderLayout.CENTER);

                    card.add(item);
                }

                // ❌ removed "Next Status" button block

                timeline.add(card);
                timeline.add(Box.createVerticalStrut(12));
            }

            JScrollPane scroll = new JScrollPane(timeline);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            root.add(scroll, BorderLayout.CENTER);
        }

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(close);
        root.add(south, BorderLayout.SOUTH);
    }
}
