package frontend;

import backend.MessageEncryption;
import backend.KeyAdministrator;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.*;
import javax.crypto.SecretKey;
import java.awt.*;
import java.awt.event.*;

public class AccountDashboard extends JFrame {

    private JTextArea infoPanel;
    private Client client;
    private String username;
    private SecretKey encryptKey;
    private SecretKey macKey;

    public AccountDashboard(Client client, String username) {
        this.client     = client;
        this.username   = username;
        this.encryptKey = KeyAdministrator.getEncryptKey();
        this.macKey     = KeyAdministrator.getMacKey();
        try { UIManager.setLookAndFeel(new FlatLightLaf()); } catch (Exception ignored) {}
        initializeUI();
    }

    private void initializeUI() {
        setTitle("SecureBank — " + username);
        setSize(440, 560);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Client.BG);

        add(Client.buildHeader(username + "'s Account",
            "Encrypted session  \u00B7  AES-256 + HMAC-SHA256"), BorderLayout.NORTH);

        // ── Center wrapper: stats card + buttons ─────────────────────
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Client.BG);

        // ── Stats strip ──────────────────────────────────────────────
        JPanel statsRow = new JPanel(new GridLayout(1, 1));
        statsRow.setBackground(Client.BG);
        statsRow.setBorder(new EmptyBorder(18, 30, 6, 30));
        JPanel card = buildStatCard("Account", username, Client.BROWN);
        statsRow.add(card);
        centerPanel.add(statsRow, BorderLayout.NORTH);

        // ── Button panel ─────────────────────────────────────────────
        JPanel buttons = new JPanel(new GridLayout(4, 1, 0, 10));
        buttons.setBackground(Client.BG);
        buttons.setBorder(new EmptyBorder(18, 44, 8, 44));

        buttons.add(dashBtn("View Funds",    Client.BROWN,   new Color(80, 58, 42),  e -> balanceUserCheck()));
        buttons.add(dashBtn("Deposit",       Client.GREEN,   Client.GREEN_H,          e -> transactionHandler("deposit")));
        buttons.add(dashBtn("Withdraw",      new Color(160, 120, 40), new Color(130, 95, 30), e -> transactionHandler("withdraw")));
        buttons.add(dashBtn("Logout",        Client.ROSE,    Client.ROSE_H,           e -> logout()));

        centerPanel.add(buttons, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        infoPanel = new JTextArea(4, 30);
        add(Client.buildInfoPane(infoPanel), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void updateInfo(Color color, String text) {
        infoPanel.setForeground(color);
        infoPanel.setText(text);
        infoPanel.revalidate();
        infoPanel.repaint();
    }

    private JPanel buildStatCard(String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Client.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Client.BORDER, 1, true),
            new EmptyBorder(14, 20, 14, 20)
        ));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Georgia", Font.BOLD, 18));
        val.setForeground(accent);
        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(new Font("Trebuchet MS", Font.PLAIN, 11));
        lbl.setForeground(Client.MUTED);
        lbl.setBorder(new EmptyBorder(4, 0, 0, 0));
        card.add(val, BorderLayout.CENTER);
        card.add(lbl, BorderLayout.SOUTH);
        return card;
    }

    private JButton dashBtn(String text, Color bg, Color hover, ActionListener a) {
        JButton b = Client.buildBtn(text, bg, hover, a);
        b.setPreferredSize(new Dimension(160, 44));
        b.setFont(new Font("Georgia", Font.BOLD, 14));
        return b;
    }

    private void transactionHandler(String type) {
        String label = type.equals("deposit") ? "Deposit" : "Withdraw";
        String amountStr = JOptionPane.showInputDialog(this,
            "Enter amount (USD):", "SecureBank \u2014 " + label, JOptionPane.PLAIN_MESSAGE);
        if (amountStr == null || amountStr.trim().isEmpty()) return;

        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                try {
                    double amount = Double.parseDouble(amountStr);
                    if (amount <= 0) {
                        SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Amount must be positive."));
                        return null;
                    }
                    
                    // Replay Prevention: Append timestamp
                    long currentTime = System.currentTimeMillis();
                    String query = type + ":" + amount + "|" + currentTime;
                    
                    String encQ  = MessageEncryption.encryptAES(query, encryptKey);
                    String mac   = MessageEncryption.generateMac(query, macKey);
                    client.getOutput().println(encQ);
                    client.getOutput().println(mac);

                    String encR = client.getInput().readLine();
                    String macR = client.getInput().readLine();
                    if (encR == null || macR == null) {
                        SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Connection lost."));
                        return null;
                    }
                    String resp = MessageEncryption.decryptAES(encR, encryptKey);
                    if (!MessageEncryption.verifyMac(resp, macR, macKey)) {
                        SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Security verification failed."));
                        return null;
                    }
                    SwingUtilities.invokeLater(() -> updateInfo(Client.SUCCESS, resp));
                } catch (NumberFormatException e) {
                    SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Invalid amount — please enter a number."));
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Transaction failed: " + e.getMessage()));
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }

    private void balanceUserCheck() {
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                try {
                    // Replay Prevention: Append timestamp
                    long currentTime = System.currentTimeMillis();
                    String query = "balance|" + currentTime;
                    
                    String encQ  = MessageEncryption.encryptAES(query, encryptKey);
                    String mac   = MessageEncryption.generateMac(query, macKey);
                    client.getOutput().println(encQ);
                    client.getOutput().println(mac);

                    String encR = client.getInput().readLine();
                    String macR = client.getInput().readLine();
                    if (encR == null || macR == null) {
                        SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Connection lost."));
                        return null;
                    }
                    String resp = MessageEncryption.decryptAES(encR, encryptKey);
                    if (!MessageEncryption.verifyMac(resp, macR, macKey)) {
                        SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Security verification failed."));
                        return null;
                    }
                    SwingUtilities.invokeLater(() -> updateInfo(Client.BROWN, resp));
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> updateInfo(Client.DANGER, "Error: " + e.getMessage()));
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }

    private void logout() {
        try {
            // Replay Prevention: Append timestamp
            long currentTime = System.currentTimeMillis();
            String query = "exit|" + currentTime;
            
            client.getOutput().println(MessageEncryption.encryptAES(query, encryptKey));
            client.getOutput().println(MessageEncryption.generateMac(query, macKey));
        } catch (Exception e) { e.printStackTrace(); }
        try {
            client.getSocket().close();
        } catch (Exception e) { e.printStackTrace(); }
        JOptionPane.showMessageDialog(this, "You have been logged out.", "SecureBank", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        new Client();
    }
}