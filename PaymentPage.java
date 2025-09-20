import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class PaymentPage extends JDialog {
    private String selected = null;

    private final String username;
    private final Map<Product,Integer> cart;
    private final OrderManager orderManager;
    private final Runnable onSuccess;
    private final Runnable onCancel;

    public PaymentPage(String username,
                       Map<Product,Integer> cart,
                       OrderManager orderManager,
                       Runnable onSuccess,
                       Runnable onCancel) {
        super((Frame) null, "Payment — " + username, true);
        this.username = username;
        this.cart = cart;
        this.orderManager = orderManager;
        this.onSuccess = onSuccess;
        this.onCancel = onCancel;

        setSize(420, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Root panel (white background)
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(new Color(245,245,250));
        setContentPane(root);

        // Header
        JLabel title = new JLabel("Payment Methods", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        root.add(title);

        // Payment methods
        String[][] methods = {
                {"bKash", "bkash.jpg"},
                {"Nagad", "nagad.jpg"},
                {"Rocket", "rocket.jpg"},
                {"NexusPay", "nexuspay.jpg"},
                {"Visa/MasterCard", "visa.jpg"},
                {"Cash on Delivery", "cod.jpg"}
        };

        ButtonGroup group = new ButtonGroup();

        for (String[] m : methods) {
            String label = m[0];
            String iconPath = m[1];

            ImageIcon icon = null;
            try {
                Image img = new ImageIcon(iconPath).getImage()
                        .getScaledInstance(28, 28, Image.SCALE_SMOOTH);
                icon = new ImageIcon(img);
            } catch (Exception ignored) {}

            // Toggle button styled like card
            JToggleButton btn = new JToggleButton();
            btn.setLayout(new BorderLayout());
            btn.setFocusPainted(false);
            btn.setBackground(Color.WHITE);
            btn.setOpaque(true);

            // left side (icon + text)
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
            left.setOpaque(false);
            JLabel iconLabel = new JLabel(icon);
            JLabel textLabel = new JLabel(label);
            textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            left.add(iconLabel);
            left.add(textLabel);

            btn.add(left, BorderLayout.WEST);

            // right side ("Connected") — but not for Cash on Delivery
            if (!label.equals("Cash on Delivery")) {
                JLabel rightLabel = new JLabel("Connected");
                rightLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                rightLabel.setForeground(new Color(120,120,120));
                btn.add(rightLabel, BorderLayout.EAST);
            }

            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230,230,230), 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));

            btn.addItemListener(e -> {
                if (btn.isSelected()) {
                    selected = label;
                    btn.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 255), 2, true));
                } else {
                    btn.setBorder(BorderFactory.createLineBorder(new Color(230,230,230), 1, true));
                }
            });

            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(340, 55));

            group.add(btn);
            root.add(btn);
            root.add(Box.createVerticalStrut(12));
        }

        // Buttons (Cancel + Continue)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        btnPanel.setBackground(new Color(245,245,250));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBackground(new Color(245,245,255));
        cancelBtn.setForeground(new Color(120,120,200));
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        cancelBtn.addActionListener(e -> {
            dispose();
            if (onCancel != null) onCancel.run();
        });

        JButton payBtn = new JButton("Continue");
        payBtn.setFocusPainted(false);
        payBtn.setBackground(new Color(100, 80, 255));
        payBtn.setForeground(Color.WHITE);
        payBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        payBtn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        payBtn.addActionListener(e -> {
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a payment method.");
                return;
            }

            for (Map.Entry<Product,Integer> entry : cart.entrySet()) {
                Product p = entry.getKey();
                int qty = entry.getValue();
                double total = p.getPrice() * qty;

                Order order = new Order(username, p.getName(), qty, total, p.getImagePath());
                orderManager.addOrder(order);
            }

            cart.clear();
            JOptionPane.showMessageDialog(this, "Payment successful!");
            dispose();
            if (onSuccess != null) onSuccess.run();
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(payBtn);
        root.add(btnPanel);
    }
}
