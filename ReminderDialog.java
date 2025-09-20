import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class ReminderDialog extends JDialog {
    private final String username;

    public ReminderDialog(JFrame owner, String username) {
        super(owner, "Set Reminder — " + username, true);
        this.username = username;

        setSize(420, 480);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel();
        root.setBackground(new Color(255, 240, 245)); // light pink
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(root);

        JLabel title = new JLabel("Set a New Reminder", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(180, 30, 90));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(20));

        // Occasion type
        JLabel typeLbl = new JLabel("Occasion Type:");
        typeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        String[] types = {"BIRTHDAY", "ANNIVERSARY", "CUSTOM"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        typeBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeBox.setMaximumSize(new Dimension(300, 30));

        // Name field
        JLabel nameLbl = new JLabel("Name / Title:");
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameField.setMaximumSize(new Dimension(300, 30));

        // Date picker
        JLabel dateLbl = new JLabel("Select Date:");
        dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);
        dateSpinner.setMaximumSize(new Dimension(300, 30));
        dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Layout
        root.add(typeLbl); root.add(typeBox); root.add(Box.createVerticalStrut(12));
        root.add(nameLbl); root.add(nameField); root.add(Box.createVerticalStrut(12));
        root.add(dateLbl); root.add(dateSpinner); root.add(Box.createVerticalStrut(20));

        // Buttons
        JButton saveBtn = new JButton("Save Reminder");
        saveBtn.setBackground(new Color(200, 40, 100));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        saveBtn.setFocusPainted(false);
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(220, 220, 220));
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        root.add(saveBtn);
        root.add(Box.createVerticalStrut(10));
        root.add(cancelBtn);

        // Action listeners
        saveBtn.addActionListener(e -> {
            String type = (String) typeBox.getSelectedItem();
            String name = nameField.getText().trim();
            Date date = (Date) dateSpinner.getValue();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a name/title.");
                return;
            }

            LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Reminder r = new Reminder(Reminder.Type.valueOf(type), name, localDate);
            ReminderManager.add(username, r);

            JOptionPane.showMessageDialog(this,
                    "Reminder saved!\n" +
                    type + " • " + name + " • " + localDate);

            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());
    }
}
