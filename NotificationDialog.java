import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class NotificationDialog extends JDialog {
    public NotificationDialog(Window owner, String username) {
        super(owner, "Notifications — " + username, ModalityType.APPLICATION_MODAL);

        setSize(460, 500);
        setLocationRelativeTo(owner);

        // Root pink background
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(255, 182, 193)); // light pink background
        setContentPane(root);

        // Header
        JLabel title = new JLabel("Notifications", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 10));
        title.setForeground(Color.WHITE); // white text on pink background
        root.add(title, BorderLayout.NORTH);

        // Notification list panel
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false); // show pink background behind cards

        List<String> messages = NotificationCenter.allMessages(username);
        if (messages.isEmpty()) {
            JLabel empty = new JLabel("No reminders yet.", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 15));
            empty.setForeground(Color.WHITE);
            listPanel.add(empty);
        } else {
            for (String msg : messages) {
                listPanel.add(notificationItem(msg, LocalDateTime.now())); // pass "now" for demo
                listPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        root.add(scroll, BorderLayout.CENTER);

        // Close button
        JButton close = new JButton("Close");
        close.setBackground(new Color(220, 20, 60));
        close.setForeground(Color.WHITE);
        close.setFocusPainted(false);
        close.addActionListener(e -> dispose());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setOpaque(false);
        south.add(close);
        root.add(south, BorderLayout.SOUTH);
    }

    /** One notification row */
    private JPanel notificationItem(String message, LocalDateTime createdAt) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Color.WHITE); // white card
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        // Left icon
        JLabel icon = new JLabel("Notification");
        icon.setFont(new Font("Segoe UI", Font.BOLD, 14));
        icon.setForeground(new Color(63, 94, 251)); // blue text
        panel.add(icon, BorderLayout.WEST);

        // Message + timestamp
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JLabel msgLbl = new JLabel(message);
        msgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        msgLbl.setForeground(new Color(60, 60, 80));

        JLabel timeLbl = new JLabel(relativeTime(createdAt));
        timeLbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        timeLbl.setForeground(Color.GRAY);

        center.add(msgLbl);
        center.add(timeLbl);

        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    /** Converts LocalDateTime into "x min ago" string */
    private String relativeTime(LocalDateTime createdAt) {
        long mins = ChronoUnit.MINUTES.between(createdAt.minusMinutes(5), LocalDateTime.now()); // demo offset
        if (mins < 1)
            return "just now";
        if (mins < 60)
            return mins + " minutes ago";
        long hours = mins / 60;
        if (hours < 24)
            return hours + " hours ago";
        long days = hours / 24;
        return days + " days ago";
    }
}
