package banking;

import java.math.BigDecimal;
import java.sql.*;

public class BankService {

    private final Connection con;

    public BankService() {
        this.con = connection.getConnection();
    }

    // Create account (starts with 1000.00)
    public boolean createAccount(String name, int passCode) {
        if (name == null || name.trim().isEmpty() || passCode <= 0) return false;
        String sql = "INSERT INTO customer(cname, balance, pass_code) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setBigDecimal(2, new BigDecimal("1000.00"));
            ps.setInt(3, passCode);
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RuntimeException("Username not available.");
        } catch (SQLException e) {
            throw new RuntimeException("Create account failed: " + e.getMessage(), e);
        }
    }

    // Login → return account snapshot (id/name/balance)
    public Account login(String name, int passCode) {
        String sql = "SELECT ac_no, cname, balance FROM customer WHERE cname = ? AND pass_code = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setInt(2, passCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3));
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }

    public Account getAccountByNo(int acNo) {
        String sql = "SELECT ac_no, cname, balance FROM customer WHERE ac_no = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, acNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3));
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Fetch account failed: " + e.getMessage(), e);
        }
    }

    public BigDecimal getBalance(int acNo) {
        String sql = "SELECT balance FROM customer WHERE ac_no = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, acNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Get balance failed: " + e.getMessage(), e);
        }
    }

    // Atomic transfer
    public void transfer(int senderAc, int receiverAc, BigDecimal amount) {
        if (senderAc <= 0 || receiverAc <= 0 || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid transfer input.");
        }

        String getBal = "SELECT balance FROM customer WHERE ac_no = ?";
        String debit  = "UPDATE customer SET balance = balance - ? WHERE ac_no = ?";
        String credit = "UPDATE customer SET balance = balance + ? WHERE ac_no = ?";
        String insTxn = "INSERT INTO txn(sender_ac, receiver_ac, amount) VALUES (?,?,?)";

        try {
            con.setAutoCommit(false);

            BigDecimal bal;
            try (PreparedStatement ps = con.prepareStatement(getBal)) {
                ps.setInt(1, senderAc);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); throw new RuntimeException("Sender not found."); }
                    bal = rs.getBigDecimal(1);
                }
            }
            if (bal.compareTo(amount) < 0) { con.rollback(); throw new RuntimeException("Insufficient balance."); }

            try (PreparedStatement d = con.prepareStatement(debit);
                 PreparedStatement c = con.prepareStatement(credit)) {
                d.setBigDecimal(1, amount); d.setInt(2, senderAc);
                if (d.executeUpdate() != 1) { con.rollback(); throw new RuntimeException("Debit failed."); }
                c.setBigDecimal(1, amount); c.setInt(2, receiverAc);
                if (c.executeUpdate() != 1) { con.rollback(); throw new RuntimeException("Credit failed."); }
            }

            try (PreparedStatement t = con.prepareStatement(insTxn)) {
                t.setInt(1, senderAc);
                t.setInt(2, receiverAc);
                t.setBigDecimal(3, amount);
                t.executeUpdate();
            }

            con.commit();
        } catch (SQLException e) {
            try { con.rollback(); } catch (Exception ignore) {}
            throw new RuntimeException("Transfer failed: " + e.getMessage(), e);
        } finally {
            try { con.setAutoCommit(true); } catch (Exception ignore) {}
        }
    }
}
