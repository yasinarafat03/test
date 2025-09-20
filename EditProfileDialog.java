import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public class EditProfileDialog extends JDialog {

    private static final String PREF_NODE = "MyAppUsers";
    private static final String KEY_USERS = "users";

    public interface ProfileUpdateListener {
        void onProfileUpdated(String newUsername, String newEmail, String newPassword);
    }

    public EditProfileDialog(Window owner,
            String currentUsername,
            String currentEmail,
            ProfileUpdateListener listener) {
        super(owner, "Edit Profile", ModalityType.APPLICATION_MODAL);

        setSize(400, 300);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new GridLayout(0, 1, 8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTextField nameField = new JTextField(currentUsername);
        JTextField emailField = new JTextField(currentEmail);
        JPasswordField passField = new JPasswordField();

        root.add(new JLabel("Name:"));
        root.add(nameField);
        root.add(new JLabel("Email:"));
        root.add(emailField);
        root.add(new JLabel("Password:"));
        root.add(passField);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPass = new String(passField.getPassword()).trim();

            if (newName.isEmpty() || newEmail.isEmpty() || newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields must be filled!");
                return;
            }

            // Update Preferences
            try {
                Preferences p = Preferences.userRoot().node(PREF_NODE);
                String csv = p.get(KEY_USERS, "");
                StringBuilder sb = new StringBuilder();
                String[] users = csv.split(",");
                boolean updated = false;

                for (String u : users) {
                    String[] parts = u.split(":");
                    if (parts[0].equals(currentUsername)) {
                        sb.append(newName).append(":").append(newPass).append(":customer");
                        updated = true;
                    } else {
                        sb.append(u);
                    }
                    sb.append(",");
                }

                if (!updated) {
                    // In case the user wasn't found, append new
                    sb.append(newName).append(":").append(newPass).append(":customer,");
                }

                if (sb.length() > 0)
                    sb.setLength(sb.length() - 1); // remove last comma
                p.put(KEY_USERS, sb.toString());

                // Notify caller
                if (listener != null) {
                    listener.onProfileUpdated(newName, newEmail, newPass);
                }

                JOptionPane.showMessageDialog(this, "Profile updated!");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating profile: " + ex.getMessage());
            }
        });

        root.add(saveBtn);
        setContentPane(root);
    }
}
