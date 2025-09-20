import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class CustomerDashboard extends JFrame {
    private final ProductDatabase db;
    private final OrderManager orderManager;
    private final String username;

    private JTextField searchField;
    private JPanel gridPanel;
    private final Map<Product, Integer> cart = new HashMap<>();

    // Filter drawer
    private JPanel filterDrawer;
    private boolean filterVisible = false;
    private Timer slideTimer;
    private int drawerWidth = 0;
    private final int drawerMaxWidth = 250;

    private JCheckBox boyCheck, girlCheck, unisexCheck;
    private JTextField minPriceField, maxPriceField;

    public CustomerDashboard(ProductDatabase db, OrderManager orderManager, String username) {
        this.db = db;
        this.orderManager = orderManager;
        this.username = username;

        setTitle("GiftSphere — " + username);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Background gradient
        JPanel root = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(239,242,247),
                        0, getHeight(), new Color(231,236,243)
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ===== Header =====
        JPanel header = new JPanel(new BorderLayout()) {
            @Override public boolean isOpaque(){ return false; }
        };
        header.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));

        JButton settingsBtn = new JButton("Settings");
        styleHeaderBtn(settingsBtn);
        settingsBtn.addActionListener(e -> {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem profileItem = new JMenuItem("Profile");
            JMenuItem reminderItem = new JMenuItem("Set Reminder");
            JMenuItem logoutItem = new JMenuItem("Logout");
            profileItem.addActionListener(ev -> new ProfileDialog(this, username, username+"@mail.com").setVisible(true));
            reminderItem.addActionListener(ev -> new ReminderDialog(this, username).setVisible(true));
            logoutItem.addActionListener(ev -> {
                dispose();
                SwingUtilities.invokeLater(() -> new LoginPage(db, orderManager).setVisible(true));
            });
            menu.add(profileItem); menu.add(reminderItem); menu.add(logoutItem);
            menu.show(settingsBtn, 0, settingsBtn.getHeight());
        });
        header.add(settingsBtn, BorderLayout.WEST);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER,10,0)) {
            @Override public boolean isOpaque(){ return false; }
        };
        searchField = new JTextField(25);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY,2,true),
                BorderFactory.createEmptyBorder(6,10,6,10)
        ));
        JButton searchBtn = new JButton("Search");
        styleShinyBtn(searchBtn, new Color(0,150,255), new Color(0,200,255));
        searchBtn.addActionListener(e -> renderGrid());
        JButton filterBtn = new JButton("Filter");
        styleShinyBtn(filterBtn, new Color(255,105,180), new Color(255,182,193));
        filterBtn.addActionListener(e -> toggleFilter());
        center.add(searchField); center.add(searchBtn); center.add(filterBtn);
        header.add(center, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,0)) {
            @Override public boolean isOpaque(){ return false; }
        };
        JButton cartBtn = new JButton("Cart");
        styleHeaderBtn(cartBtn);
        cartBtn.addActionListener(e -> new PurchaseProductPage(db, orderManager, username, cart).setVisible(true));
        JButton trackBtn = new JButton("Track Orders");
        styleHeaderBtn(trackBtn);
        trackBtn.addActionListener(e -> {
            new TrackOrderDialog(this, username, orderManager).setVisible(true);
        });

        JButton bellBtn = new JButton("Notification");
        styleHeaderBtn(bellBtn);
        bellBtn.addActionListener(e -> new NotificationDialog(this, username).setVisible(true));
        right.add(cartBtn); right.add(trackBtn); right.add(bellBtn);
        header.add(right, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // ===== Product grid =====
        gridPanel = new JPanel(new GridLayout(0,4,20,20)) {
            @Override public boolean isOpaque(){ return false; }
        };
        JScrollPane sc = new JScrollPane(gridPanel);
        sc.setOpaque(false);
        sc.getViewport().setOpaque(false);
        sc.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        root.add(sc, BorderLayout.CENTER);

        // ===== Filter drawer =====
        filterDrawer = new JPanel();
        filterDrawer.setLayout(new BoxLayout(filterDrawer, BoxLayout.Y_AXIS));
        filterDrawer.setBackground(new Color(255,192,203));
        filterDrawer.setPreferredSize(new Dimension(0,getHeight()));
        root.add(filterDrawer, BorderLayout.WEST);

        boyCheck=new JCheckBox("Boy"); girlCheck=new JCheckBox("Girl"); unisexCheck=new JCheckBox("Unisex");
        minPriceField=new JTextField(); maxPriceField=new JTextField();
        filterDrawer.add(boyCheck); filterDrawer.add(girlCheck); filterDrawer.add(unisexCheck);
        filterDrawer.add(new JLabel("Min Price:")); filterDrawer.add(minPriceField);
        filterDrawer.add(new JLabel("Max Price:")); filterDrawer.add(maxPriceField);

        JButton applyBtn=new JButton("Apply");
        applyBtn.addActionListener(e->{renderGrid(); toggleFilter();});
        JButton clearBtn=new JButton("Clear");
        clearBtn.addActionListener(e->{
            boyCheck.setSelected(false); girlCheck.setSelected(false); unisexCheck.setSelected(false);
            minPriceField.setText(""); maxPriceField.setText(""); renderGrid(); toggleFilter();
        });
        filterDrawer.add(applyBtn); filterDrawer.add(clearBtn);

        renderGrid();
    }

    private void toggleFilter() {
        if (slideTimer!=null && slideTimer.isRunning()) return;
        filterVisible=!filterVisible;
        slideTimer=new Timer(5, e->{
            if (filterVisible) { drawerWidth+=10; if (drawerWidth>=drawerMaxWidth){
                drawerWidth=drawerMaxWidth; slideTimer.stop();}}
            else { drawerWidth-=10; if (drawerWidth<=0){drawerWidth=0; slideTimer.stop();}}
            filterDrawer.setPreferredSize(new Dimension(drawerWidth,getHeight()));
            filterDrawer.revalidate();
        });
        slideTimer.start();
    }

    private void renderGrid() {
        gridPanel.removeAll();
        String keyword = searchField.getText().trim().toLowerCase();
        double minPrice=0, maxPrice=Double.MAX_VALUE;
        try{ if(!minPriceField.getText().isBlank()) minPrice=Double.parseDouble(minPriceField.getText()); }catch(Exception ignored){}
        try{ if(!maxPriceField.getText().isBlank()) maxPrice=Double.parseDouble(maxPriceField.getText()); }catch(Exception ignored){}

        for (Product p : db.all()) {
            if (!keyword.isEmpty() && !p.getName().toLowerCase().contains(keyword)) continue;
            if (boyCheck.isSelected() && !"Boy".equalsIgnoreCase(p.getGender())) continue;
            if (girlCheck.isSelected() && !"Girl".equalsIgnoreCase(p.getGender())) continue;
            if (unisexCheck.isSelected() && !"Unisex".equalsIgnoreCase(p.getGender())) continue;
            if (p.getPrice()<minPrice || p.getPrice()>maxPrice) continue;

            JPanel card = createStyledCard();
            card.setPreferredSize(new Dimension(260, 380));

            String imgFile = p.getName().toLowerCase().replaceAll("\\s+","")+".jpg";
            ImageIcon icon = new ImageIcon(imgFile);
            Image scaled = icon.getImage().getScaledInstance(240,160,Image.SCALE_SMOOTH);
            JLabel pic = new JLabel(new ImageIcon(scaled), JLabel.CENTER);
            pic.setPreferredSize(new Dimension(240,160));

            JLabel title = new JLabel(p.getName(), JLabel.CENTER);
            title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
            title.setForeground(new Color(33,37,41));

            JLabel subtitle = new JLabel("<html><center>Elegant " + p.getName() + " perfect for special occasions</center></html>", JLabel.CENTER);
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            subtitle.setForeground(new Color(108,117,125));

            JLabel price = new JLabel("৳" + p.getPrice(), JLabel.CENTER);
            price.setFont(new Font("Segoe UI", Font.BOLD, 17));
            price.setForeground(new Color(46,204,113));

            JPanel infoBox = new JPanel(new GridLayout(3,1,0,4));
            infoBox.setOpaque(false);
            infoBox.add(title);
            infoBox.add(subtitle);
            infoBox.add(price);

            JButton addToCart = new JButton("Add to Cart");
            styleMintBtn(addToCart);
            addToCart.addActionListener(e->{
                cart.put(p, cart.getOrDefault(p,0)+1);
                JOptionPane.showMessageDialog(this,p.getName()+" added to cart.");
            });

            JPanel buttonBox = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonBox.setOpaque(false);
            buttonBox.add(addToCart);

            card.add(pic, BorderLayout.NORTH);
            card.add(infoBox, BorderLayout.CENTER);
            card.add(buttonBox, BorderLayout.SOUTH);

            gridPanel.add(card);
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createStyledCard(){
        JPanel panel = new JPanel(new BorderLayout(10,10)){
            @Override protected void paintComponent(Graphics g){
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),25,25);
                g2.setColor(new Color(220,220,230));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,25,25);
            }
        };
        panel.setPreferredSize(new Dimension(260,380));
        return panel;
    }

    private void styleHeaderBtn(JButton b){
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(new Color(50,50,70));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
    }

    private void styleShinyBtn(JButton b, Color c1, Color c2){
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI(){
            @Override public void paint(Graphics g,JComponent c){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,c1,b.getWidth(),b.getHeight(),c2));
                g2.fillRoundRect(0,0,b.getWidth(),b.getHeight(),20,20);
                g2.dispose(); super.paint(g,c);
            }
        });
    }

    private void styleMintBtn(JButton b){
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(46,204,113));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160,35));
        b.addChangeListener(e -> {
            if (b.getModel().isRollover()) {
                b.setBackground(new Color(39,174,96));
            } else {
                b.setBackground(new Color(46,204,113));
            }
        });
    }
}
