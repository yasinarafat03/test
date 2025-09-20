// AdminDashboard.java — big buttons + white cards with auto-resized images
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.prefs.Preferences;

public class AdminDashboard extends JFrame {
    private final ProductDatabase db;
    private final OrderManager orderManager;
    private final String adminUser;

    public AdminDashboard(ProductDatabase db, OrderManager orderManager, String adminUser) {
        this.db = db;
        this.orderManager = orderManager;
        this.adminUser = adminUser;

        setTitle("Admin Dashboard — " + adminUser);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 247, 252));
        setContentPane(root);

        // ===== Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        header.add(title, BorderLayout.WEST);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchWrap.setOpaque(false);

        JTextField searchField = new JTextField(26);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 245)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        JButton searchBtn = new JButton("Search");
        styleFlat(searchBtn);

        searchWrap.add(searchField);
        searchWrap.add(searchBtn);
        header.add(searchWrap, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // ===== Main layout
        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        root.add(main, BorderLayout.CENTER);

        // --- Functional cards row (Top 5 buttons, now larger + shadow)
        JPanel funcCards = new JPanel(new GridLayout(1, 5, 20, 0));
        funcCards.setOpaque(false);
        funcCards.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        CardButton addBtn = new CardButton("Add Product", new Color(14, 165, 233));
        CardButton delBtn = new CardButton("Delete Product", new Color(239, 68, 68));
        CardButton viewBtn = new CardButton("View Orders", new Color(34, 197, 94));
        CardButton updBtn = new CardButton("Update Delivery", new Color(234, 179, 8));
        CardButton outBtn = new CardButton("Logout", new Color(99, 102, 241));

        funcCards.add(addBtn);
        funcCards.add(delBtn);
        funcCards.add(viewBtn);
        funcCards.add(updBtn);
        funcCards.add(outBtn);

        main.add(funcCards, BorderLayout.NORTH);

        // --- Center grid (all 7 cards in uniform grid 2x4)
        JPanel grid = new JPanel(new GridLayout(2, 4, 20, 20));
        grid.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        grid.setOpaque(false);

        grid.add(new WhiteCard("📊 Data Analytics", "data.jpg"));
        grid.add(new WhiteCard("💵 Finance Flow", "finance.jpg"));
        grid.add(new WhiteCard("⭐ Upgrade to Pro", "pro.jpg"));
        grid.add(new WhiteCard("🛒 Recent Orders", "orders.jpg"));

        grid.add(new WhiteCard("📧 Email Subscriptions", "email.jpg"));
        grid.add(new WhiteCard("📈 Daily Sales", "sales.jpg"));
        grid.add(new WhiteCard("📑 Summary", "summary.jpg"));
        grid.add(new WhiteCard("⚙ System Health", "system.jpg"));

        main.add(grid, BorderLayout.CENTER);

        // ===== Actions
        addBtn.addActionListener(e -> new AddProductPage(db).setVisible(true));
        delBtn.addActionListener(e -> new DeleteProductPage(db).setVisible(true));
        viewBtn.addActionListener(e -> new ViewOrdersPage(orderManager).setVisible(true));
        updBtn.addActionListener(e -> new UpdateDeliveryStatusPage(orderManager).setVisible(true));
        outBtn.addActionListener(e -> doLogout());

        Runnable doSearch = () -> {
            String q = searchField.getText().trim();
            new SearchProductPage(db, q).setVisible(true);
        };
        searchBtn.addActionListener(e -> doSearch.run());
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doSearch.run();
            }
        });
    }

    private void styleFlat(JButton b) {
        b.setBackground(new Color(245, 247, 252));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }

    private void doLogout() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Log out from admin?", "Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        Preferences.userRoot().node("giftsphere.login").putBoolean("remember", false);

        dispose();
        SwingUtilities.invokeLater(() -> new LoginPage(db, orderManager).setVisible(true));
    }

    // ===== Custom colored card button with hover + shadow
    static class CardButton extends JButton {
        private final Color baseColor;

        CardButton(String text, Color color) {
            super(text);
            this.baseColor = color;
            setFocusPainted(false);
            setFont(getFont().deriveFont(Font.BOLD, 22f));
            setForeground(Color.WHITE);
            setBackground(color);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20)); // bigger padding

            // shadow effect
            setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override
                public void paint(Graphics g, JComponent c) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    g2.setColor(new Color(0, 0, 0, 50));
                    g2.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 6, 20, 20);

                    g2.setColor(baseColor);
                    g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 20, 20);

                    g2.dispose();
                    super.paint(g, c);
                }
            });

            // hover gradient + shadow
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                        @Override
                        public void paint(Graphics g, JComponent c) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                            g2.setColor(new Color(0, 0, 0, 80));
                            g2.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 6, 20, 20);

                            g2.setPaint(new GradientPaint(0, 0, baseColor.brighter(),
                                    getWidth(), getHeight(), baseColor.darker()));
                            g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 20, 20);

                            g2.dispose();
                            super.paint(g, c);
                        }
                    });
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                        @Override
                        public void paint(Graphics g, JComponent c) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                            g2.setColor(new Color(0, 0, 0, 50));
                            g2.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 6, 20, 20);

                            g2.setColor(baseColor);
                            g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 20, 20);

                            g2.dispose();
                            super.paint(g, c);
                        }
                    });
                    repaint();
                }
            });
        }
    }

    // ===== White shadow cards with auto-resized image
    static class WhiteCard extends JPanel {
        WhiteCard(String title, String imagePath) {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(280, 220));

            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 6, 0, new Color(220, 220, 220)),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 10, 0, new Color(200, 200, 200)),
                            BorderFactory.createEmptyBorder(12, 12, 12, 12)
                    ));
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 6, 0, new Color(220, 220, 220)),
                            BorderFactory.createEmptyBorder(12, 12, 12, 12)
                    ));
                    repaint();
                }
            });

            JLabel t = new JLabel(title);
            t.setFont(t.getFont().deriveFont(Font.BOLD, 14f));
            add(t, BorderLayout.NORTH);

            JLabel imgLabel;
            if (imagePath != null && !imagePath.isEmpty()) {
                try {
                    BufferedImage img = ImageIO.read(new File(imagePath));
                    if (img != null) {
                        Image scaled = img.getScaledInstance(350, 220, Image.SCALE_SMOOTH);
                        imgLabel = new JLabel(new ImageIcon(scaled));
                    } else {
                        imgLabel = new JLabel("No Image", SwingConstants.CENTER);
                    }
                } catch (Exception e) {
                    imgLabel = new JLabel("No Image", SwingConstants.CENTER);
                }
            } else {
                imgLabel = new JLabel("No Image", SwingConstants.CENTER);
            }
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
            add(imgLabel, BorderLayout.CENTER);
        }
    }
}
