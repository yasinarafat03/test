import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class PurchaseProductPage extends JFrame {
    public PurchaseProductPage(ProductDatabase db, OrderManager orderManager, String username, Map<Product, Integer> cart) {
        setTitle("Your Gift Bag — " + username);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] cols = {"Image", "Product Name", "Price (৳)", "Quantity", "Subtotal (৳)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return ImageIcon.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        double total = 0;
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            Product p = entry.getKey();
            int qty = entry.getValue();
            double subtotal = p.getPrice() * qty;
            total += subtotal;

            // build product image
            String imgFile = p.getName().toLowerCase().replaceAll("\\s+", "") + ".jpg";
            ImageIcon icon = new ImageIcon(imgFile);
            Image scaled = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaled);

            model.addRow(new Object[]{scaledIcon, p.getName(), p.getPrice(), qty, subtotal});
        }

        JTable table = new JTable(model);
        table.setRowHeight(60);
        JScrollPane scrollPane = new JScrollPane(table);

        JLabel totalLabel = new JLabel("Total: ৳" + total);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton checkoutBtn = new JButton("Checkout");
        checkoutBtn.setBackground(new Color(220, 20, 60));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        checkoutBtn.setFocusPainted(false);

        // 🔗 Connect to PaymentPage
        checkoutBtn.addActionListener(e -> {
            // ✅ First validate stock before proceeding
            for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
                Product p = entry.getKey();
                int requestedQty = entry.getValue();
                int stock = p.getStock();

                if (requestedQty > stock) {
                    JOptionPane.showMessageDialog(this,
                            "Stock out. You can't buy more products.\n" +
                                    p.getName() + " available: " + stock + ", requested: " + requestedQty,
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return; // stop checkout process
                }
            }

            // ✅ If all stock is valid, proceed to payment
            PaymentPage paymentPage = new PaymentPage(
                    username,
                    cart,           // pass the cart map
                    orderManager,   // pass the shared OrderManager
                    () -> {         // on success
                        // reduce stock after successful payment
                        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
                            Product p = entry.getKey();
                            int requestedQty = entry.getValue();
                            p.setStock(p.getStock() - requestedQty);
                        }

                        JOptionPane.showMessageDialog(this, "Payment successful! Order placed.");
                        cart.clear();
                        dispose();
                    },
                    () -> {         // on cancel
                        JOptionPane.showMessageDialog(this, "Payment cancelled.");
                    }
            );
            paymentPage.setVisible(true);
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(totalLabel, BorderLayout.CENTER);
        bottom.add(checkoutBtn, BorderLayout.EAST);

        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
    }
}