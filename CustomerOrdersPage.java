import javax.swing.*;
import java.awt.*;

public class CustomerOrdersPage extends JFrame {
    public CustomerOrdersPage(OrderManager orderManager, String username) {
        setTitle("My Orders — " + username);
        setSize(700, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = Bg.set(this, Bg.Kind.CUSTOMER);
        root.setLayout(new GridBagLayout());

        JPanel card = UI.transparentCard(16);
        card.setLayout(new BorderLayout(10,10));
        root.add(card);

        JLabel title = UI.h1("Your Orders");
        card.add(title, BorderLayout.NORTH);

        var items = orderManager.byUser(username).stream().map(Order::toString).toArray(String[]::new);
        JList<String> list = new JList<>(items);
        list.setOpaque(false);
        list.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean focus) {
                JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, sel, focus);
                c.setOpaque(false);
                c.setForeground(Color.WHITE);
                return c;
            }
        });
        JScrollPane sp = new JScrollPane(list);
        sp.setOpaque(false); sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        card.add(sp, BorderLayout.CENTER);
    }
}
