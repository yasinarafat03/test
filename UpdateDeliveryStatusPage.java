import javax.swing.*;
import java.awt.*;
import java.util.List;

public class UpdateDeliveryStatusPage extends JFrame {
    public UpdateDeliveryStatusPage(OrderManager orderManager) {
        setTitle("Update Delivery Status");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Root background orange like your screenshot
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(255, 165, 0)); // orange background
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(root);

        JLabel header = new JLabel("Update Delivery Status", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        root.add(header, BorderLayout.NORTH);

        JPanel timelinePanel = new JPanel();
        timelinePanel.setLayout(new BoxLayout(timelinePanel, BoxLayout.Y_AXIS));
        timelinePanel.setOpaque(false);

        List<Order> orders = orderManager.all();

        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No orders yet.", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 18));
            empty.setForeground(Color.WHITE);
            root.add(empty, BorderLayout.CENTER);
        } else {
            for (int i = 0; i < orders.size(); i++) {
                Order order = orders.get(i);

                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBackground(new Color(255, 255, 255, 220));
                card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

                JLabel orderTitle = new JLabel(order.getProductName() + " (Qty " + order.getQuantity() + ")");
                orderTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
                orderTitle.setForeground(new Color(50, 50, 70));
                card.add(orderTitle);
                card.add(Box.createVerticalStrut(10));

                // Timeline
                Order.Status[] statuses = Order.Status.values();
                for (Order.Status st : statuses) {
                    JPanel row = new JPanel(new BorderLayout());
                    row.setOpaque(false);
                    row.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                    JLabel dot = new JLabel("●");
                    dot.setFont(new Font("Segoe UI", Font.BOLD, 18));
                    dot.setForeground(st.ordinal() <= order.getStatus().ordinal()
                            ? new Color(0, 180, 0) // green if done
                            : new Color(180, 180, 180)); // grey if pending
                    row.add(dot, BorderLayout.WEST);

                    JLabel lbl = new JLabel(st.name());
                    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    lbl.setForeground(st.ordinal() <= order.getStatus().ordinal()
                            ? new Color(0, 120, 0)
                            : new Color(120, 120, 120));
                    row.add(lbl, BorderLayout.CENTER);

                    card.add(row);
                }

                // Next status button
                JButton nextBtn = new JButton("Next Status");
                nextBtn.setAlignmentX(Component.RIGHT_ALIGNMENT);
                nextBtn.addActionListener(e -> {
                    Order.Status cur = order.getStatus();
                    if (cur.ordinal() < Order.Status.values().length - 1) {
                        order.setStatus(Order.Status.values()[cur.ordinal() + 1]);
                        dispose();
                        new UpdateDeliveryStatusPage(orderManager).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this, "Already Delivered!");
                    }
                });
                card.add(Box.createVerticalStrut(10));
                card.add(nextBtn);

                timelinePanel.add(card);
                timelinePanel.add(Box.createVerticalStrut(15));
            }

            JScrollPane scroll = new JScrollPane(timelinePanel);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            root.add(scroll, BorderLayout.CENTER);
        }
    }
}
