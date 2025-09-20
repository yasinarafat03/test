import javax.swing.*;
import java.awt.*;

public class ProfileDialog extends JDialog {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    public ProfileDialog(JFrame owner, String username, String email) {
        this(owner, username, "", email, "N/A");
    }

    public ProfileDialog(JFrame owner, String fName, String lName,
                         String mail, String phn) {
        super(owner, "My Profile", true);

        this.firstName = fName;
        this.lastName = lName;
        this.email = mail;
        this.phone = phn;

        setSize(700, 800);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(63, 94, 251),
                        getWidth(), getHeight(), new Color(252, 70, 107));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setLayout(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        setContentPane(root);

        JPanel profileCard = glassCard();
        profileCard.setLayout(new BorderLayout(20, 20));

        // Content
        JPanel content = new JPanel(new GridLayout(4, 1, 0, 15));
        content.setOpaque(false);

        JLabel fNameLbl = styledLabel("First Name: " + this.firstName);
        JLabel lNameLbl = styledLabel("Last Name: " + this.lastName);
        JLabel emailLbl = styledLabel("Email: " + this.email);
        JLabel phoneLbl = styledLabel("Phone: " + this.phone);

        content.add(fNameLbl);
        content.add(lNameLbl);
        content.add(emailLbl);
        content.add(phoneLbl);
        profileCard.add(content, BorderLayout.CENTER);

        // Buttons
        JButton editBtn = styledButton("Edit");
        JButton saveBtn = styledButton("Save");
        saveBtn.setVisible(false);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setOpaque(false);
        btnPanel.add(editBtn);
        btnPanel.add(saveBtn);
        profileCard.add(btnPanel, BorderLayout.SOUTH);

        root.add(profileCard, BorderLayout.CENTER);

        // Editable fields
        JTextField fNameField = createTextField(this.firstName);
        JTextField lNameField = createTextField(this.lastName);
        JTextField emailField = createTextField(this.email);
        JTextField phoneField = createTextField(this.phone);

        editBtn.addActionListener(e -> {
            content.removeAll();
            content.add(labeledField("First Name", fNameField));
            content.add(labeledField("Last Name", lNameField));
            content.add(labeledField("Email", emailField));
            content.add(labeledField("Phone", phoneField));
            editBtn.setVisible(false);
            saveBtn.setVisible(true);
            profileCard.revalidate();
            profileCard.repaint();
        });

        saveBtn.addActionListener(e -> {
            this.firstName = fNameField.getText().trim();
            this.lastName = lNameField.getText().trim();
            this.email = emailField.getText().trim();
            this.phone = phoneField.getText().trim();

            content.removeAll();
            content.add(styledLabel("First Name: " + this.firstName));
            content.add(styledLabel("Last Name: " + this.lastName));
            content.add(styledLabel("Email: " + this.email));
            content.add(styledLabel("Phone: " + this.phone));
            editBtn.setVisible(true);
            saveBtn.setVisible(false);

            profileCard.revalidate();
            profileCard.repaint();
        });
    }

    private JPanel glassCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 80));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setColor(new Color(255, 255, 255, 150));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        return card;
    }

    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lbl.setForeground(new Color(30, 30, 30));
        return lbl;
    }

    private JPanel labeledField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);
        JLabel lbl = new JLabel(label + ": ");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(new Color(50, 50, 50));
        panel.add(lbl, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(63, 94, 251));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(52, 73, 200));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(63, 94, 251));
            }
        });
        return btn;
    }

    private JTextField createTextField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return field;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProfileDialog dialog = new ProfileDialog(
                    null, "John", "Doe", "john.doe@mail.com", "+123456789");
            dialog.setVisible(true);
        });
    }
}
