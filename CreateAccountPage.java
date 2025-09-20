import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.prefs.Preferences;

/** Rounded border */
class RoundedBorder extends AbstractBorder {
    private final int radius;
    private final Color color;
    public RoundedBorder(int radius, Color color) {
        this.radius = radius; this.color = color;
    }
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
        g2.dispose();
    }
}

/** Placeholder text field */
class HintTextField extends JTextField {
    private final String hint;
    public HintTextField(String hint) { this.hint = hint; }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.GRAY);
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            g2.drawString(hint, 12, getHeight()/2 + getFont().getSize()/2 - 2);
            g2.dispose();
        }
    }
}

/** Placeholder password field */
class HintPasswordField extends JPasswordField {
    private final String hint;
    public HintPasswordField(String hint) { this.hint = hint; }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPassword().length == 0) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.GRAY);
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            g2.drawString(hint, 12, getHeight()/2 + getFont().getSize()/2 - 2);
            g2.dispose();
        }
    }
}

public class CreateAccountPage extends JFrame {
    private static final String PREF_NODE = "giftsphere.login";
    private static final String KEY_USERS = "extraUsers";

    private HintTextField nameField, emailField;
    private HintPasswordField passField;

    private final ProductDatabase db;
    private final OrderManager orderManager;

    public CreateAccountPage(ProductDatabase db, OrderManager orderManager) {
        this.db = db; this.orderManager = orderManager;

        setTitle("GiftSphere — Create Account");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Gradient background
        JPanel root = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0,0,new Color(255,20,147),
                        0,getHeight(),new Color(123,31,162));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        root.setLayout(new GridBagLayout());
        setContentPane(root);

        // White card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(30,40,30,40));
        card.setPreferredSize(new Dimension(350, 400));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(12,0,12,0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx=0; c.weightx=1.0;

        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(100,0,150));
        c.gridy=0; card.add(title,c);

        // Name (letters only)
        nameField = new HintTextField("Name");
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18, new Color(200,200,200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        // Block invalid chars at typing time
        nameField.addKeyListener(new KeyAdapter() {
            @Override public void keyTyped(KeyEvent e) {
                char ch = e.getKeyChar();
                if (!Character.isLetter(ch) && ch != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });
        c.gridy=1; card.add(nameField,c);

        // Email
        emailField = new HintTextField("E-mail");
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18, new Color(200,200,200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        c.gridy=2; card.add(emailField,c);

        // Password
        passField = new HintPasswordField("Password");
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18, new Color(200,200,200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        c.gridy=3; card.add(passField,c);

        // Buttons
        JPanel buttons = new JPanel(new GridLayout(1,2,10,0));
        buttons.setOpaque(false);

        JButton signUp = new JButton("SIGN UP") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0,new Color(219,39,119),
                        getWidth(), getHeight(), new Color(124,58,237));
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        signUp.setForeground(Color.WHITE);
        signUp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        signUp.setOpaque(false);
        signUp.setContentAreaFilled(false);
        signUp.setBorderPainted(false);
        signUp.setFocusPainted(false);

        JButton signIn = new JButton("SIGN IN");
        signIn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        signIn.setBackground(new Color(240,240,240));
        signIn.setFocusPainted(false);

        buttons.add(signUp); buttons.add(signIn);
        c.gridy=4; card.add(buttons,c);

        root.add(card,new GridBagConstraints());

        // Actions
        signUp.addActionListener(e -> handleSignUp());
        signIn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginPage(db, orderManager).setVisible(true));
        });
    }

    private void handleSignUp() {
        String user = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pass = new String(passField.getPassword());

        if (user.isBlank() || email.isBlank() || pass.isBlank()) {
            JOptionPane.showMessageDialog(this,"All fields required!");
            return;
        }
        if (!user.chars().allMatch(Character::isLetter)) {
            JOptionPane.showMessageDialog(this,"Username must contain only letters!");
            return;
        }

        Preferences p = Preferences.userRoot().node(PREF_NODE);
        String csv = p.get(KEY_USERS,"");
        if (!csv.isBlank()) csv += ",";
        csv += user+":"+pass+":customer";
        p.put(KEY_USERS,csv);

        JOptionPane.showMessageDialog(this,"Account created! Logging in...");
        dispose();
        SwingUtilities.invokeLater(() -> new CustomerDashboard(db, orderManager, user).setVisible(true));
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            ProductDatabase db = new ProductDatabase();
            OrderManager orderManager = new OrderManager();
            new CreateAccountPage(db, orderManager).setVisible(true);
        });
    }
}
