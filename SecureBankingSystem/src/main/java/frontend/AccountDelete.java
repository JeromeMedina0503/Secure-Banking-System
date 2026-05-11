package frontend;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.IOException;

public class AccountDelete extends JFrame {

    private JTextField     username;
    private JPasswordField password, confirmPassword;
    private JTextArea      infoPanel;
    private Client         client;

    public AccountDelete(Client client) {
        this.client = client;
        setTitle("SecureBank — Delete Account");
        setSize(460, 390);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Client.BG);

        // Danger-toned header — rose underline instead of brown
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Client.SURFACE);
        h.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Client.ROSE),
            new EmptyBorder(20, 30, 16, 30)
        ));
        JLabel tl = new JLabel("Delete Account");
        tl.setFont(Client.F_TITLE);
        tl.setForeground(Client.ROSE);
        JLabel sl = new JLabel("This action is permanent and cannot be undone");
        sl.setFont(Client.F_SUB);
        sl.setForeground(Client.MUTED);
        sl.setBorder(new EmptyBorder(4, 2, 0, 0));
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.add(tl); inner.add(sl);
        h.add(inner, BorderLayout.CENTER);
        add(h, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Client.BG);
        form.setBorder(new EmptyBorder(24, 44, 12, 44));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(9, 8, 9, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        username        = styledField();
        password        = styledPass();
        confirmPassword = styledPass();

        addRow(form, g, 0, "Username",         username);
        addRow(form, g, 1, "Password",         password);
        addRow(form, g, 2, "Confirm Password", confirmPassword);

        g.gridy = 3; g.gridx = 0; g.weightx = 0.5;
        form.add(Client.buildBtn("Delete Account", Client.ROSE,  Client.ROSE_H, e -> confirmDelete()), g);
        g.gridx = 1;
        form.add(Client.buildBtn("Back",           Client.BROWN, new Color(80, 58, 42), e -> dispose()), g);

        add(form, BorderLayout.CENTER);

        infoPanel = new JTextArea(3, 30);
        add(Client.buildInfoPane(infoPanel), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy = row; g.gridx = 0; g.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(Client.F_LABEL);
        l.setForeground(Client.TEXT);
        p.add(l, g);
        g.gridx = 1; g.weightx = 1;
        p.add(field, g);
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(Client.F_INPUT);
        Client.styleField(f);
        return f;
    }

    private JPasswordField styledPass() {
        JPasswordField f = new JPasswordField();
        f.setFont(Client.F_INPUT);
        Client.styleField(f);
        return f;
    }

    private void confirmDelete() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently delete your account?\nThis cannot be undone.",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) deleteUser();
    }

    private void deleteUser() {
        String u  = username.getText();
        String p  = new String(password.getPassword());
        String cp = new String(confirmPassword.getPassword());

        if (u.isEmpty() || p.isEmpty()) {
            infoPanel.setForeground(Client.DANGER);
            infoPanel.setText("Username and password cannot be empty.");
            return;
        }
        if (!p.equals(cp)) {
            infoPanel.setForeground(Client.DANGER);
            infoPanel.setText("Passwords do not match. Please try again.");
            return;
        }
        try {
            client.getOutput().println("3");
            client.getOutput().println(u);
            client.getOutput().println(p);
            String response = client.getInput().readLine();
            if (response != null && response.contains("successfully")) {
                infoPanel.setForeground(Client.SUCCESS);
                infoPanel.setText(response);
            } else {
                infoPanel.setForeground(Client.DANGER);
                infoPanel.setText(response != null ? response : "No response from server.");
            }
        } catch (IOException e) {
            infoPanel.setForeground(Client.DANGER);
            infoPanel.setText("Error communicating with server.");
            e.printStackTrace();
        }
    }
}
