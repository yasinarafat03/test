import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class FilterResultsDialog extends JDialog {
    public FilterResultsDialog(JFrame owner, List<Product> products,
                               Map<Product,Integer> cart) {
        super(owner, "Results", true);
        setSize(520, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Filtered Products", SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        JPanel list = new JPanel(new GridLayout(0, 1, 10, 10));
        list.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        for (Product p : products) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230,230,230),1,true),
                    BorderFactory.createEmptyBorder(8,8,8,8)
            ));

            JLabel name = new JLabel("<html><b>" + p.getName() + "</b> — " + p.getPrice() + "৳"
                    + " <span style='color:#888;'>(" + p.getGender() + ")</span></html>");
            JButton add = new JButton("Add to Cart");
            add.addActionListener(e -> {
                if (p.getStock() <= 0) { JOptionPane.showMessageDialog(this, "Out of stock!"); return; }
                cart.put(p, cart.getOrDefault(p, 0) + 1);
                JOptionPane.showMessageDialog(this, p.getName() + " added.");
            });

            card.add(name, BorderLayout.CENTER);
            card.add(add, BorderLayout.EAST);
            list.add(card);
        }

        add(new JScrollPane(list), BorderLayout.CENTER);
    }
}
