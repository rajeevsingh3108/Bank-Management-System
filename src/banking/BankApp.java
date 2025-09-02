package banking;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class BankApp extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final BankService service = new BankService();

    // State after login
    private Account current;

    public BankApp() {
        super("Rajeev Bank");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(null);

        root.add(buildAuthPanel(), "auth");
        root.add(buildDashboardPanel(), "dash");

        add(root);
        cards.show(root, "auth");
    }

    private JPanel buildAuthPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Login", buildLoginPanel());
        tabs.addTab("Create Account", buildRegisterPanel());

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(16,16,16,16));
        JLabel title = new JLabel("Welcome to InBank", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        p.add(title, BorderLayout.NORTH);
        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildLoginPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16,16,16,16));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8,8,8,8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField name = new JTextField(18);
        JPasswordField pass = new JPasswordField(18);
        JButton login = new JButton("Login");

        gc.gridx=0; gc.gridy=0; form.add(new JLabel("Username:"), gc);
        gc.gridx=1; form.add(name, gc);
        gc.gridx=0; gc.gridy=1; form.add(new JLabel("Password (numbers):"), gc);
        gc.gridx=1; form.add(pass, gc);
        gc.gridx=1; gc.gridy=2;
        form.add(login, gc);

        login.addActionListener(e -> {
            try {
                String n = name.getText().trim();
                int code = Integer.parseInt(new String(pass.getPassword()).trim());
                Account a = service.login(n, code);
                if (a == null) {
                    JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login", JOptionPane.WARNING_MESSAGE);
                } else {
                    current = a;
                    refreshDashboard();
                    cards.show(root, "dash");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Password must be a number.", "Login", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Login", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(form, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel buildRegisterPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16,16,16,16));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8,8,8,8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField name = new JTextField(18);
        JPasswordField pass = new JPasswordField(18);
        JButton create = new JButton("Create Account");

        gc.gridx=0; gc.gridy=0; form.add(new JLabel("New Username:"), gc);
        gc.gridx=1; form.add(name, gc);
        gc.gridx=0; gc.gridy=1; form.add(new JLabel("Password (numbers):"), gc);
        gc.gridx=1; form.add(pass, gc);
        gc.gridx=1; gc.gridy=2; form.add(create, gc);

        create.addActionListener(e -> {
            try {
                String n = name.getText().trim();
                int code = Integer.parseInt(new String(pass.getPassword()).trim());
                boolean ok = service.createAccount(n, code);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Account created! Default balance ₹1000. Login now.");
                } else {
                    JOptionPane.showMessageDialog(this, "Could not create account.", "Register", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Password must be a number.", "Register", JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Register", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(form, BorderLayout.NORTH);
        return wrap;
    }

    // Dashboard components
    private final JLabel welcome = new JLabel("Hello,", SwingConstants.LEFT);
    private final JLabel balance = new JLabel("Balance: ₹0.00", SwingConstants.LEFT);
    private final JTextField receiverField = new JTextField(12);
    private final JTextField amountField = new JTextField(12);

    private JPanel buildDashboardPanel() {
        JPanel dash = new JPanel(new BorderLayout());
        dash.setBorder(new EmptyBorder(16,16,16,16));

        // Header
        JPanel header = new JPanel(new GridLayout(2,1,4,4));
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 18f));
        balance.setFont(balance.getFont().deriveFont(Font.PLAIN, 16f));
        header.add(welcome);
        header.add(balance);

        // Transfer box
        JPanel transfer = new JPanel(new GridBagLayout());
        transfer.setBorder(BorderFactory.createTitledBorder("Transfer Money"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JButton send = new JButton("Send");
        JButton refresh = new JButton("Refresh Balance");
        JButton logout = new JButton("Logout");

        gc.gridx=0; gc.gridy=0; transfer.add(new JLabel("Receiver A/c No:"), gc);
        gc.gridx=1; transfer.add(receiverField, gc);
        gc.gridx=0; gc.gridy=1; transfer.add(new JLabel("Amount (₹):"), gc);
        gc.gridx=1; transfer.add(amountField, gc);
        gc.gridx=1; gc.gridy=2; transfer.add(send, gc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(refresh);
        actions.add(logout);

        dash.add(header, BorderLayout.NORTH);
        dash.add(transfer, BorderLayout.CENTER);
        dash.add(actions, BorderLayout.SOUTH);

        // Actions
        refresh.addActionListener(e -> refreshDashboard());

        logout.addActionListener(e -> {
            current = null;
            receiverField.setText("");
            amountField.setText("");
            cards.show(root, "auth");
        });

        send.addActionListener(e -> {
            if (current == null) return;
            try {
                int rc = Integer.parseInt(receiverField.getText().trim());
                BigDecimal amt = new BigDecimal(amountField.getText().trim());
                service.transfer(current.getAcNo(), rc, amt);
                JOptionPane.showMessageDialog(this, "Transfer successful!");
                refreshDashboard();
                amountField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid numbers for account and amount.", "Transfer", JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Transfer", JOptionPane.ERROR_MESSAGE);
            }
        });

        return dash;
    }

    private void refreshDashboard() {
        if (current == null) return;
        Account fresh = service.getAccountByNo(current.getAcNo());
        if (fresh != null) current = fresh;
        welcome.setText("Hello, " + current.getName() + " (A/c " + current.getAcNo() + ")");
        balance.setText("Balance: ₹" + current.getBalance().toPlainString());
    }

    public static void main(String[] args) {
        // Simple check that DB is reachable early
        try { connection.getConnection(); }
        catch (Exception e) {
            JOptionPane.showMessageDialog(null, "DB connect failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new BankApp().setVisible(true));
    }
}
