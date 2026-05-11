package frontend;

import backend.KeyAdministrator;
import com.formdev.flatlaf.FlatLightLaf;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

public class Client {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 4444;

    // ── Warm Library Theme ──────────────────────────────────────────────
    static final Color BG       = new Color(237, 234, 228); // warm off-white page
    static final Color SURFACE  = new Color(255, 255, 255); // card white
    static final Color BROWN    = new Color(60,  43,  31);  // dark walnut (header rows)
    static final Color GREEN    = new Color(45,  90,  61);  // forest green (primary btn)
    static final Color GREEN_H  = new Color(34,  70,  47);  // green hover
    static final Color ROSE     = new Color(160, 48,  64);  // muted rose (danger)
    static final Color ROSE_H   = new Color(130, 35,  50);  // rose hover
    static final Color NEUTRAL  = new Color(100, 90,  80);  // neutral btn
    static final Color TEXT     = new Color(44,  31,  20);  // dark brown text
    static final Color MUTED    = new Color(120, 108, 96);  // secondary text
    static final Color BORDER   = new Color(213, 207, 200); // warm gray border
    static final Color SUCCESS  = new Color(45,  120, 80);  // success green
    static final Color DANGER   = new Color(160, 48,  64);  // error red

    static final Font F_TITLE  = new Font("Georgia",      Font.BOLD,  22);
    static final Font F_SUB    = new Font("Georgia",      Font.ITALIC, 12);
    static final Font F_LABEL  = new Font("Georgia",      Font.PLAIN, 14);
    static final Font F_INPUT  = new Font("Trebuchet MS", Font.PLAIN, 13);
    static final Font F_BTN    = new Font("Trebuchet MS", Font.BOLD,  13);
    static final Font F_INFO   = new Font("Trebuchet MS", Font.PLAIN, 12);
    // ────────────────────────────────────────────────────────────────────

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private JFrame frame;
    private JTextField username;
    private JPasswordField password;
    private JTextArea infoPanel;

    public Client() {
        try { UIManager.setLookAndFeel(new FlatLightLaf()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(this::initialize);
    }

    // ── Shared header factory ──────────────────────────────────────────
    static JPanel buildHeader(String title, String sub) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(SURFACE);
        h.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            new EmptyBorder(20, 30, 16, 30)
        ));
        JLabel tl = new JLabel(title);
        tl.setFont(F_TITLE);
        tl.setForeground(TEXT);
        JLabel sl = new JLabel(sub);
        sl.setFont(F_SUB);
        sl.setForeground(MUTED);
        sl.setBorder(new EmptyBorder(4, 2, 0, 0));
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.add(tl);
        inner.add(sl);
        h.add(inner, BorderLayout.CENTER);
        return h;
    }

    // ── Styled text field ──────────────────────────────────────────────
    static void styleField(JComponent c) {
        c.setBackground(SURFACE);
        c.setForeground(TEXT);
        c.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(4, 8, 4, 8)
        ));
        c.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                c.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BROWN, 1, true),
                    new EmptyBorder(4, 8, 4, 8)
                ));
            }
            public void focusLost(FocusEvent e) {
                c.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(4, 8, 4, 8)
                ));
            }
        });
    }

    // ── Shared button factory ──────────────────────────────────────────
    static JButton buildBtn(String text, Color bg, Color hover, ActionListener a) {
        JButton b = new JButton(text);
        b.setFont(F_BTN);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.addActionListener(a);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            public void mouseExited (MouseEvent e) { b.setBackground(bg); }
        });
        return b;
    }

    // ── Shared info-panel factory ──────────────────────────────────────
    static JScrollPane buildInfoPane(JTextArea area) {
        area.setEditable(false);
        area.setFont(F_INFO);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(248, 245, 241));
        area.setForeground(MUTED);
        area.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(10, 14, 10, 10)
        ));
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(new EmptyBorder(10, 28, 20, 28));
        sp.getViewport().setBackground(new Color(248, 245, 241));
        return sp;
    }

    // ── initialize ─────────────────────────────────────────────────────
    private void initialize() {
        frame = new JFrame("SecureBank — Client Terminal");
        frame.setSize(460, 440);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(BG);

        frame.add(buildHeader("SecureBank", "Secure banking client  \u00B7  localhost:" + PORT), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG);
        form.setBorder(new EmptyBorder(28, 40, 12, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(9, 8, 9, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        // Username
        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        JLabel ul = new JLabel("Username");
        ul.setFont(F_LABEL); ul.setForeground(TEXT);
        form.add(ul, g);
        g.gridx = 1; g.weightx = 1;
        username = new JTextField(15);
        username.setFont(F_INPUT);
        styleField(username);
        form.add(username, g);

        // Password
        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        JLabel pl = new JLabel("Password");
        pl.setFont(F_LABEL); pl.setForeground(TEXT);
        form.add(pl, g);
        g.gridx = 1; g.weightx = 1;
        password = new JPasswordField(15);
        password.setFont(F_INPUT);
        styleField(password);
        form.add(password, g);

        // Buttons row 1
        g.gridy = 2; g.gridx = 0; g.weightx = 0.5;
        form.add(buildBtn("Register",       GREEN,   GREEN_H, e -> new AccountRegister(this)), g);
        g.gridx = 1;
        form.add(buildBtn("Delete Account", ROSE,    ROSE_H,  e -> new AccountDelete(this)), g);

        // Buttons row 2
        g.gridy = 3; g.gridx = 0;
        form.add(buildBtn("Login",          BROWN,   new Color(80, 58, 42), e -> login()), g);
        g.gridx = 1;
        form.add(buildBtn("Exit",           NEUTRAL, new Color(80, 72, 64), e -> System.exit(0)), g);

        frame.add(form, BorderLayout.CENTER);

        infoPanel = new JTextArea(3, 30);
        frame.add(buildInfoPane(infoPanel), BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        SwingUtilities.updateComponentTreeUI(frame);

        try {
            socket = new Socket(SERVER_ADDRESS, PORT);
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            infoPanel.setForeground(SUCCESS);
            infoPanel.setText("Connected to SecureBank server.");
        } catch (IOException e) {
            infoPanel.setForeground(DANGER);
            infoPanel.setText("Cannot reach server. Please ensure the server is running.");
            e.printStackTrace();
        }
    }

    private void login() {
        String u = username.getText().trim();
        String p = new String(password.getPassword()).trim();
        if (u.isEmpty() || p.isEmpty()) {
            infoPanel.setForeground(DANGER);
            infoPanel.setText("Please enter both username and password.");
            return;
        }
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                try {
                    // RSA SETUP: Generate Client Key Pair
                    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
                    keyGen.initialize(2048);
                    KeyPair keyPair = keyGen.generateKeyPair();
                    PublicKey clientPublicKey = keyPair.getPublic();
                    PrivateKey clientPrivateKey = keyPair.getPrivate();

                    // Send Login Action Code
                    out.println("1"); 
                    
                    // Send Public Key to Server (Base64 Encoded)
                    String pubKeyBase64 = Base64.getEncoder().encodeToString(clientPublicKey.getEncoded());
                    out.println(pubKeyBase64);
                    
                    // Send Username and Password
                    out.println(u); 
                    out.println(p);

                    String resp = in.readLine();
                    if (resp == null) return false;
                    
                    if (resp.contains("successful")) {
                        // Receive the RSA-encrypted session keys
                        String encryptedEk = in.readLine();
                        String encryptedMk = in.readLine();
                        
                        // Set up the RSA Cipher to decrypt with the Private Key
                        Cipher rsaCipher = Cipher.getInstance("RSA");
                        rsaCipher.init(Cipher.DECRYPT_MODE, clientPrivateKey);
                        
                        // Decrypt the AES and MAC keys
                        byte[] decodedEkBytes = rsaCipher.doFinal(Base64.getDecoder().decode(encryptedEk));
                        byte[] decodedMkBytes = rsaCipher.doFinal(Base64.getDecoder().decode(encryptedMk));

                        SecretKey encKey = new SecretKeySpec(decodedEkBytes, "AES");
                        SecretKey macKey = new SecretKeySpec(decodedMkBytes, "HmacSHA256");
                        
                        KeyAdministrator.generateKeys(encKey, macKey);
                        return true;
                    }
                    return false;
                } catch (Exception e) { 
                    e.printStackTrace(); 
                    return false; 
                }
            }
            @Override protected void done() {
                try {
                    if (get()) {
                        infoPanel.setForeground(SUCCESS);
                        infoPanel.setText("Authentication successful. Opening dashboard\u2026");
                        SwingUtilities.invokeLater(() -> {
                            new AccountDashboard(Client.this, u);
                            frame.dispose();
                        });
                    } else {
                        infoPanel.setForeground(DANGER);
                        infoPanel.setText("Invalid credentials. Please try again.");
                        username.setText(""); password.setText("");
                    }
                } catch (Exception e) {
                    infoPanel.setForeground(DANGER);
                    infoPanel.setText("Login error. Please retry.");
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    public PrintWriter    getOutput() { return out; }
    public BufferedReader getInput()  { return in; }
    public Socket         getSocket() { return socket; }

    public static void main(String[] args) { new Client(); }