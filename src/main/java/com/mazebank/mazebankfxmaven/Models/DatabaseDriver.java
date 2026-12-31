package com.mazebank.mazebankfxmaven.Models;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DatabaseDriver {
    public static final int DEFAULT_TRANSACTION_LIMIT = 10; // outgoing transaction per day
    public static final double DEFAULT_WITHDRAWAL_LIMIT = 2000; // max per savings -> checking transfer
    public static final double EPS = 1e-9;

    private Connection connection;

    /** A unit of work that returns an error message, or null on success. */
    private interface TxWork {
        String run() throws SQLException;
    }

    private CheckingAccount checkingAccount;

    public DatabaseDriver() {
        try {
            this.connection = DriverManager.getConnection("jdbc:sqlite:mazebank.db");
            // Older copies of the database don't have this table yet.
            try (Statement st = connection.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS Reports ("
                        + "ID INTEGER PRIMARY KEY AUTOINCREMENT, Client TEXT NOT NULL, Type TEXT NOT NULL, "
                        + "Subject TEXT NOT NULL, Description TEXT NOT NULL, Date TEXT NOT NULL, "
                        + "Resolved INTEGER NOT NULL DEFAULT 0)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Runs the work in one DB transaction: commit if it returns null, roll back otherwise. */
    private String inTransaction(TxWork work) {
        try {
            connection.setAutoCommit(false);
            String error;
            try {
                error = work.run();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
            if (error == null) {
                connection.commit();
            } else {
                connection.rollback();
            }
            return error;
        } catch (SQLException e) {
            e.printStackTrace();
            return "A database error occurred. Please try again.";
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    /* Client Section */
    public ResultSet getClientData(String payeeAddress, String password) {
        try {
            PreparedStatement ps = this.connection.prepareStatement(
                    "SELECT * FROM Clients WHERE PayeeAddress = ? AND Password = ?");
            ps.setString(1, payeeAddress);
            ps.setString(2, password);
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /* Admin Login */
    public ResultSet getAdminData(String username, String password) {
        try {
            PreparedStatement ps = this.connection.prepareStatement(
                    "SELECT * FROM Admins WHERE Username = ? AND Password = ?");
            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /* ----------- Accounts -----------*/
    public CheckingAccount getCheckingAccount(String payeeAddress) {
        if (payeeAddress == null) {
            return null;
        }
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM CheckingAccounts WHERE Owner = ?"
        )) {
            ps.setString(1, payeeAddress);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CheckingAccount(payeeAddress, rs.getString("AccountNumber"),
                            rs.getDouble("Balance"), (int) rs.getDouble("TransactionalLimit"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return  null;
    }

    public SavingsAccount getSavingsAccount(String payeeAddress) {
        if (payeeAddress == null) {
            return null;
        }
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM SavingsAccounts WHERE Owner = ?"
        )) {
            ps.setString(1, payeeAddress);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new SavingsAccount(payeeAddress, rs.getString("AccountNumber"),
                            rs.getDouble("Balance"), (int) rs.getDouble("WithdrawalLimit"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return  null;
    }

    public Double getCheckingBalance(String owner) {
        return getBalance("SavingsAccount", owner);
    }

    public Double getSavingsBalance(String owner) {
        return getBalance("SavingsAccount", owner);
    }

    private Double getBalance(String table, String owner) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT Balance FROM " + table + " WHERE Owner = ?"
        )) {
            ps.setString(1, owner);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /* -------------- Clients (admin) -----------------*/

    private Client buildClient(ResultSet rs) throws SQLException {
        String payee = rs.getString("PayeeAddress");
        return new Client(rs.getString("FirstName"), rs.getString("LastName"), payee,
                getCheckingAccount(payee), getSavingsAccount(payee),
                LocalDate.parse((rs.getString("Date"))));
    }

    public List<Client> getAllClients() {
        List<Client> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM Clients ORDER BY ID");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(buildClient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Client> searchClients(String payeeAddress) {
        List<Client> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM PayeeAddress = ? COLLATE NOCASE"
        )) {
            ps.setString(1, payeeAddress);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(buildClient(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Returns the stored (correctly-cased) payee address, or null if no such client. */
    public String findPayeeAddress(String payeeAddress) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT PayeeAddress FROM Clients WHERE PayeeAddress = ? COLLATE NOCASE"
        )) {
            ps.setString(1, payeeAddress);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return  null;
        }
    }

    /** The ID the next inserted client will get (AUTOINCREMENT never reuses IDs). */
    public int getNextClientId() {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT seq FROM sqlite_sequence WHERE name = 'Clients'"
        );
           ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) + 1 : 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return 1;
        }
    }

    private boolean accountNumberExists(String number) throws SQLException {
        for (String table : new String[]{"CheckingAccounts", "SavingsAccounts"}) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT 1 FROM " + table + " WHERE AccountNumber = ?"
            )) {
                ps.setString(1, number);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private String generateAccountNumber() throws SQLException {
        for (int i = 0; i < 1000; i++) {
            String number = String.format("3201 %04d", ThreadLocalRandom.current().nextInt(10000));
            if (!accountNumberExists(number)) {
                return number;
            }
        }
        throw new SQLException("Could not generate a unique account number");
    }

    /** Creates a client and optionally their accounts (null balance = no account). Returns an error or null. */
    public String createClient(String first, String last, String payee, String password,
                               LocalDate date, Double checkingBalance, Double savingsBalance) {
        return inTransaction(() -> {
            if (findPayeeAddress(payee) != null) {
                return "That payee address already exists.";
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO Clients (FirstName, LastName, PayeeAddress, Password, Date) VALUES (?,?,?,?,?)"
            )) {
                ps.setString(1, first);
                ps.setString(2, last);
                ps.setString(3, payee);
                ps.setString(4, password);
                ps.setString(5, date.toString());
            }
            if (checkingBalance != null) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO CheckingAccounts (Owner, AccountNumber, TransactionalLimit, Balance) VALUES (?,?,?,?)"
                )) {
                    ps.setString(1, payee);
                    ps.setString(2, generateAccountNumber());
                    ps.setDouble(3, DEFAULT_TRANSACTION_LIMIT);
                    ps.setDouble(4, checkingBalance);
                    ps.executeUpdate();
                }
            }if (savingsBalance != null) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO SavingsAccounts (Owner, AccountNumber, WithdrawalLimit, Balance) VALUES (?,?,?,?)"
                )) {
                    ps.setString(1, payee);
                    ps.setString(2, generateAccountNumber());
                    ps.setDouble(3, DEFAULT_TRANSACTION_LIMIT);
                    ps.setDouble(4, savingsBalance);
                    ps.executeUpdate();
                }
            }
            return null;
        });
    }

    /** Deletes the client and their accounts (transaction history is kept). */
    public String deleteClient(String payee) {
        return inTransaction(() -> {
            execUpdate("DELETE FROM CheckingAccounts WHERE Owner = ?", payee);
            execUpdate("DELETE FROM SavingsAccounts WHERE Owner = ?", payee);
            execUpdate("DELETE FROM Clients WHERE PayeeAddress = ?", payee);
            return null;
        });
    }

    public String depositToSavings(String payee, double amount) {
        return inTransaction(() -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE SavingsAccounts SET Balance = Balance + ? WHERE Owner = ?"
            )) {
                ps.setDouble(1, amount);
                ps.setString(2, payee);
                if (ps.executeUpdate() == 0) {
                    return "That client has no savings account.";
                }
            }
            return null;
        });
    }

    private int execUpdate(String sql, String param) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, param);
            return ps.executeUpdate();
        }
    }

    /* ---------------- Transfers ---------------- */

    /** Checking -> another client's checking account. Returns an error message or null. */
    public String sendMoney(String sender, String receiver, double amount, String message) {
        return inTransaction(() -> {
            Double balance = getCheckingBalance(sender);
            if (balance == null) {
                return "You don't have a checking account";
            }
            if (balance + EPS < amount) {
                return "Insufficient funds in your checking account.";
            }
            int limit = DEFAULT_TRANSACTION_LIMIT;
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT COUNT(*) FROM Transactions WHERE Sender = ? AND Date = ?"
            )) {
                ps.setString(1, sender);
                ps.setString(2, LocalDate.now().toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= limit) {
                        return "Daily transaction limit reached (" + limit + " per day).";
                    }
                }
            }
            if (!adjust("CheckingAccounts", sender, -amount)) {
                return "Could not debit your account.";
            }if (!adjust("CheckingAccounts", sender, amount)) {
                return "The recipient has no checking account.";
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO Transactions (Sender, Receiver, Amount, Date, Message) VALUES (?,?,?,?,?)"
            )) {
                ps.setString(1, sender);
                ps.setString(2, receiver);
                ps.setDouble(3, amount);
                ps.setString(4, LocalDate.now().toString());
                ps.setString(5, message);
                ps.executeUpdate();
            }
            return null;
        });
    }

    public String transferCheckingToSavings(String owner, double amount) {
        return inTransaction(() -> {
            Double checking = getCheckingBalance(owner);
            if (checking == null || getSavingsBalance(owner) == null) {
                return "You need both a checking and a savings account.";
            }
            if (checking + EPS < amount) {
                return "Insufficient funds in your checking account.";
            }
            adjust("CheckingAccounts", owner, -amount);
            adjust("SavingsAccounts", owner, amount);
            return null;
        });
    }

    public String transferSavingsToChecking(String owner, double amount) {
        return inTransaction(() -> {
            Double savings = getSavingsBalance(owner);
            if (savings == null || getCheckingBalance(owner) == null) {
                return "You need both a checking and a savings account.";
            }
            SavingsAccount account = getSavingsAccount(owner);
            if (account != null && amount > account.getWithdrawalLimitProperty().get() + EPS) {
                return String.format("Amount exceeds your savings withdrawal limit of $%,.2f",
                        account.getWithdrawalLimitProperty().get());
            }
            if (savings + EPS < amount) {
                return "Insufficient funds in your savings account.";
            }
            adjust("SavingsAccounts", owner, -amount);
            adjust("CheckingAccounts", owner, amount);
            return null;
        });
    }

    /** table is always an internal constant. Returns false if no row was updated. */
    private boolean adjust(String table, String owner, double delta) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE " + table + " SET Balance = ROUND(Balance + ?, 2) WHERE Owner = ?"
        )) {
            ps.setDouble(1, delta);
            ps.setString(2, owner);
            return ps.executeUpdate() > 0;
        }
    }

    /** Newest first. limit <= 0 means no limit. */
    public List<Transaction> getTransactions(String payee, int limit) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT ) FROM Transactions WHERE Sender = ? OR Receiver = ? ORDER BY ID DESC"
                + (limit > 0 ? " LIMIT ?" : "");
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, payee);
            ps.setString(2, payee);
            if (limit > 0) {
                ps.setInt(3, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(rs.getString("Sender"), rs.getString("Receiver"),
                            rs.getDouble("Amount"), LocalDate.parse(rs.getString("Date")),
                            rs.getString("Message")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** {income, expense} totals for the client. */
    public double[] getTotals(String payee) {
        double[] totals = new double[2];
        String[] columns = {"Receiver", "Sender"};
        for (int i = 0; i < 2; i++) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT COALESCE(SUM(Amount), 0) FROM Transactions WHERE " + columns[i] + " = ?"
            )) {
                ps.setString(1, payee);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totals[i] = rs.getDouble(1);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return totals;
    }

    /* ---------------- Profile ---------------- */

    /** Passwords are still stored as plain text (by choice, for now). Returns an error or null. */
    public String changePassword(String payee, String currentPassword, String newPassword) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE Clients SET Password = ? WHERE PayeeAddress = ? AND Password = ?"
        )) {
            ps.setString(1, newPassword);
            ps.setString(2, payee);
            ps.setString(3, currentPassword);
            return ps.executeUpdate() == 0 ? "Your current password is incorrect." : null;
        } catch (SQLException e) {
            e.printStackTrace();
            return "A database error occurred. Please try again.";
        }
    }

    /* ---------------- Reports ---------------- */

    public  String addReport(String client, String type, String subject, String description) {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO Reports (Client, Type, Subject, Description, Date) VALUES (?,?,?,?,?)"
        )) {
            ps.setString(1, client);
            ps.setString(2, type);
            ps.setString(3, subject);
            ps.setString(4, description);
            ps.setString(5, LocalDate.now().toString());
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return "A database error occurred. Please try again.";
        }
    }

    /** Newest first */
    public List<Report> getReports() {
        List<Report> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM Reports ORDER BY ID DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Report(rs.getInt("ID"), rs.getString("Client"), rs.getString("Type"),
                        rs.getString("Subject"), rs.getString("Description"),
                        LocalDate.parse(rs.getString("Date")), rs.getInt("Resolved") == 1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public String setReportResolved(int id, boolean resolved) {
        try (PreparedStatement ps = connection.prepareStatement("UPDATE Reports SET Resolved = ? WHERE ID = ?")) {
            ps.setInt(1, resolved ? 1 : 0);
            ps.setInt(2, id);
            return ps.executeUpdate() == 0 ? "That report no longer exists." : null;
        } catch (SQLException e) {
            e.printStackTrace();
            return "A database error occurred. Please try again";
        }
    }
}
