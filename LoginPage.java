import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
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

public class LoginPage extends JFrame {
    private final ProductDatabase db;
    private final OrderManager orderManager;

    private final Map<String,String> users = new HashMap<>();
    private final Map<String,String> roles = new HashMap<>();

    private HintTextField usernameField;
    private HintPasswordField passwordField;
    private JCheckBox rememberMe;

    private static final String PREF_NODE = "giftsphere.login";
    private static final String KEY_USERS = "extraUsers";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_LASTUSER = "lastUser";
    private static final String KEY_LASTROLE = "lastRole";

    public LoginPage(ProductDatabase db, OrderManager orderManager) {
        this.db = db; this.orderManager = orderManager;
        seedDefaults();
        loadUsersFromPrefs();

        setTitle("GiftSphere — Login");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Root
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(231, 211, 233));
        setContentPane(root);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 35, 45));
        header.setPreferredSize(new Dimension(800, 50));
        JLabel brand = new JLabel("   🌸 GiftSphere");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);
        header.add(brand, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel(new GridLayout(1,2));
        content.setOpaque(false);
        root.add(content, BorderLayout.CENTER);

        // Left card
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        content.add(card);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10,10,10,10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Welcome!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(165,43,129));
        c.gridx=0; c.gridy=0; c.gridwidth=2;
        card.add(title, c);

        JLabel subtitle = new JLabel("Please login to your account");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.DARK_GRAY);
        c.gridy=1;
        card.add(subtitle, c);

        usernameField = new HintTextField("Username");
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18, new Color(200,160,200)),
                BorderFactory.createEmptyBorder(10,12,10,12)
        ));
        usernameField.addKeyListener(new KeyAdapter() {
            @Override public void keyTyped(KeyEvent e) {
                char ch = e.getKeyChar();
                if (!Character.isLetter(ch) && ch != KeyEvent.VK_BACK_SPACE) e.consume();
            }
        });
        c.gridy=2; card.add(usernameField, c);

        passwordField = new HintPasswordField("Password");
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18, new Color(200,160,200)),
                BorderFactory.createEmptyBorder(10,12,10,12)
        ));
        c.gridy=3; card.add(passwordField, c);

        rememberMe = new JCheckBox("Remember me");
        rememberMe.setOpaque(false);
        rememberMe.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton loginBtn = new JButton("LOGIN") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0,new Color(219,39,119),
                        getWidth(), getHeight(), new Color(124,58,237));
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);

                GradientPaint shine = new GradientPaint(0,0,new Color(255,255,255,120),
                        0,getHeight()/2,new Color(255,255,255,0));
                g2.setPaint(shine);
                g2.fillRoundRect(0,0,getWidth(),getHeight()/2,20,20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginBtn.setOpaque(false);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);

        c.gridy=4; c.gridwidth=1; c.gridx=0; card.add(rememberMe, c);
        c.gridx=1; card.add(loginBtn, c);

        JButton createBtn = new JButton("Create Account");
        createBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        createBtn.setForeground(new Color(120,40,120));
        createBtn.setOpaque(false);
        createBtn.setContentAreaFilled(false);
        createBtn.setBorder(BorderFactory.createEmptyBorder());
        createBtn.setFocusPainted(false);
        c.gridy=5; c.gridx=0; c.gridwidth=2; card.add(createBtn, c);

        // Right illustration
        ImageIcon icon = new ImageIcon("logo.jpg");
        Image scaled = icon.getImage().getScaledInstance(350, 350, Image.SCALE_SMOOTH);
        JLabel illustration = new JLabel(new ImageIcon(scaled));
        illustration.setHorizontalAlignment(SwingConstants.CENTER);
        content.add(illustration);

        // Actions
        loginBtn.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());
        createBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new CreateAccountPage(db, orderManager).setVisible(true));
        });
    }

    private void doLogin() {
        String u = usernameField.getText().trim();
        String pw = new String(passwordField.getPassword());
        if (!users.containsKey(u) || !users.get(u).equals(pw)) {
            JOptionPane.showMessageDialog(this, "Invalid username/password");
            return;
        }
        String role = roles.getOrDefault(u, "customer");
        dispose();
        if ("admin".equalsIgnoreCase(role)) {
            new AdminDashboard(db, orderManager, u).setVisible(true);
        } else {
            new CustomerDashboard(db, orderManager, u).setVisible(true);
        }
    }

    private void seedDefaults() {
        users.put("admin","admin123"); roles.put("admin","admin");
        users.put("alice","1234");     roles.put("alice","customer");
    }

    private void loadUsersFromPrefs() {
        Preferences p = Preferences.userRoot().node(PREF_NODE);
        String csv = p.get(KEY_USERS, "");
        if (!csv.isBlank()) {
            for (String part : csv.split(",")) {
                String[] tri = part.split(":");
                if (tri.length==3) { users.put(tri[0], tri[1]); roles.put(tri[0], tri[2]); }
            }
        }
    }

    // === For testing LoginPage directly ===
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            ProductDatabase db = new ProductDatabase();
            OrderManager orderManager = new OrderManager();
            new LoginPage(db, orderManager).setVisible(true);
        });
    }

    // For Main auto-login check
    public static boolean tryAutoLogin(ProductDatabase db, OrderManager orderManager) {
        Preferences p = Preferences.userRoot().node(PREF_NODE);
        boolean remember = p.getBoolean(KEY_REMEMBER, false);
        String user = p.get(KEY_LASTUSER, "");
        String role = p.get(KEY_LASTROLE, "");
        if (remember && !user.isBlank() && !role.isBlank()) {
            SwingUtilities.invokeLater(() -> {
                if ("admin".equalsIgnoreCase(role)) {
                    new AdminDashboard(db, orderManager, user).setVisible(true);
                } else {
                    new CustomerDashboard(db, orderManager, user).setVisible(true);
                }
            });
            return true;
        }
        return false;
    }
}
