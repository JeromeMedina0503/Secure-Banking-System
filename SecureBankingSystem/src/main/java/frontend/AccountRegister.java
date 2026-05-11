package frontend;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.IOException;

public class AccountRegister extends JFrame {

    private JTextField     username, deposit;
    private JPasswordField password, confirmPassword;
    private JTextArea      infoPanel;
    private Client         client;

    public AccountRegister(Client client) {
        this.client = client;
        setTitle("SecureBank — Create Account");
        setSize(460, 430);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Client.BG);

        add(Client.buildHeader("Create Account", "Register a new SecureBank account"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Client.BG);
        form.setBorder(new EmptyBorder(24, 44, 12, 44));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(9, 8, 9, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        username        = styledField();
        password        = styledPass();
        confirmPassword = styledPass();
        deposit         = styledField();

        addRow(form, g, 0, "Username",         username);
        addRow(form, g, 1, "Password",         password);
        addRow(form, g, 2, "Confirm Password", confirmPassword);
        addRow(form, g, 3, "Initial Deposit",  deposit);

        g.gridy = 4; g.gridx = 0; g.weightx = 0.5;
        form.add(Client.buildBtn("Register", Client.GREEN, Client.GREEN_H, e -> registerUser()), g);
        g.gridx = 1;
        form.add(Client.buildBtn("Back",     Client.BROWN, new Color(80, 58, 42), e -> dispose()), g);

        add(form, BorderLayout.CENTER);

        infoPanel = new JTextArea(2, 30);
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

    private void registerUser() {
        String u  = username.getText();
        String p  = new String(password.getPassword());
        String cp = new String(confirmPassword.getPassword());
        String d  = deposit.getText();

        if (u.isEmpty() || p.isEmpty() || d.isEmpty()) {
            infoPanel.setForeground(Client.DANGER);
            infoPanel.setText("All fields must be filled.");
            return;
        }
        if (!p.equals(cp)) {
            infoPanel.setForeground(Client.DANGER);
            infoPanel.setText("Passwords do not match. Please try again.");
            return;
        }
        try {
            client.getOutput().println("2");
            client.getOutput().println(u);
            client.getOutput().println(p);
            client.getOutput().println(d);
            String response = client.getInput().readLine();
            if (response != null && response.contains("successful")) {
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
