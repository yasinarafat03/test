import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ProductFormDialog extends JDialog {
    private final ProductDatabase db;
    private final Product existing;
    private final Runnable onSave;

    private JTextField nameField, priceField, stockField, imgField;
    private JComboBox<String> genderBox;

    public ProductFormDialog(Window owner, ProductDatabase db, Product existing, Runnable onSave) {
        super(owner, existing == null ? "Add Product" : "Edit Product", ModalityType.APPLICATION_MODAL);
        this.db = db;
        this.existing = existing;
        this.onSave = onSave;

        setSize(420, 450);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(245,230,250),
                        0,getHeight(),new Color(255,240,245)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(root);

        nameField = new JTextField(existing != null ? existing.getName() : "");
        priceField = new JTextField(existing != null ? String.valueOf(existing.getPrice()) : "");
        stockField = new JTextField(existing != null ? String.valueOf(existing.getStock()) : "");
        imgField = new JTextField(existing != null ? existing.getImagePath() : "");

        genderBox = new JComboBox<>(new String[]{"Boy", "Girl", "Unisex"});
        if (existing != null) genderBox.setSelectedItem(existing.getGender());

        root.add(labeled("Name", nameField));
        root.add(labeled("Price (৳)", priceField));
        root.add(labeled("Stock", stockField));
        root.add(labeled("Gender", genderBox));
        root.add(labeled("Image Path", imgField));

        JButton browse = new JButton("Browse...");
        browse.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                imgField.setText(f.getAbsolutePath());
            }
        });
        styleGradientBtn(browse, new Color(139,92,246), new Color(124,58,237));
        root.add(Box.createVerticalStrut(8));
        root.add(browse);

        JButton save = new JButton("Save");
        styleGradientBtn(save, new Color(16,185,129), new Color(5,150,105));
        save.addActionListener(e -> handleSave());
        root.add(Box.createVerticalStrut(15));
        root.add(save);
    }

    private JPanel labeled(String lbl, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(5, 5)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g.setColor(new Color(220,220,220));
                g.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        p.add(l, BorderLayout.WEST);
        p.add(comp, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Short.MAX_VALUE, 45));
        return p;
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

    private void handleSave() {
        try {
            String name = nameField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            String gender = (String) genderBox.getSelectedItem();
            String img = imgField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name required!");
                return;
            }

            if (existing != null) {
                existing.setName(name);
                existing.setPrice(price);
                existing.setStock(stock);
                existing.setGender(gender);
                existing.setImagePath(img);
            } else {
                db.add(new Product(name, price, gender, stock, img));
            }

            onSave.run();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }
}
