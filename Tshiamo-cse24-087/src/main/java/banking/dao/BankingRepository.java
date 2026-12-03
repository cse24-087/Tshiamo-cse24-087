package banking.dao;

import banking.model.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** JDBC persistence boundary for users, customers, accounts, and transactions. */
public class BankingRepository {
    private static final String URL = "jdbc:sqlite:banking-assignment.db";

    public BankingRepository() { initialize(); }

    private Connection connect() throws SQLException {
        try { Class.forName("org.sqlite.JDBC"); }
        catch (ClassNotFoundException e) { throw new SQLException("SQLite JDBC driver is missing.", e); }
        Connection connection = DriverManager.getConnection(URL);
        try (Statement statement = connection.createStatement()) { statement.execute("PRAGMA foreign_keys = ON"); }
        return connection;
    }

    private void initialize() {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS customers(id INTEGER PRIMARY KEY, first_name TEXT NOT NULL, last_name TEXT NOT NULL, address TEXT NOT NULL, employer_name TEXT, employer_address TEXT)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users(username TEXT PRIMARY KEY, password_hash TEXT NOT NULL, role TEXT NOT NULL, customer_id INTEGER REFERENCES customers(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS accounts(id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER NOT NULL REFERENCES customers(id), account_number TEXT NOT NULL UNIQUE, type TEXT NOT NULL, branch TEXT NOT NULL, balance TEXT NOT NULL, employer_name TEXT, employer_address TEXT)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS transactions(id INTEGER PRIMARY KEY AUTOINCREMENT, account_id INTEGER NOT NULL REFERENCES accounts(id), type TEXT NOT NULL, amount TEXT NOT NULL, created_at TEXT NOT NULL)");
            try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM customers")) {
                if (rs.next() && rs.getInt(1) == 0) seed(c);
            }
        } catch (SQLException e) { throw new IllegalStateException("Could not initialize banking database: " + e.getMessage(), e); }
    }

    private void seed(Connection c) throws SQLException {
        String[] customerSql = {"INSERT INTO customers VALUES(1,'Katlego','Sekgoma','Gaborone','Acme Corp','Gaborone')",
                "INSERT INTO customers VALUES(2,'Alice','Moloi','Francistown',NULL,NULL)",
                "INSERT INTO customers VALUES(3,'Brian','Kgosietsile','Maun','Botswana Ltd','Maun')",
                "INSERT INTO customers VALUES(4,'Dineo','Modise','Gaborone','SmallBiz Pty','Gaborone')"};
        for (String sql : customerSql) c.createStatement().executeUpdate(sql);
        try (PreparedStatement p = c.prepareStatement("INSERT INTO users VALUES(?,?,?,?)")) {
            addUser(p, "customer1", "1234", "CUSTOMER", 1L);
            addUser(p, "customer2", "1234", "CUSTOMER", 2L);
            addUser(p, "employee1", "emp123", "EMPLOYEE", null);
        }
        String[][] accounts = {
                {"1","SAVINGS","SAV-001","1200.00",null,null}, {"1","INVESTMENT","INV-001","1500.00",null,null},
                {"1","CHEQUE","CHK-001","300.00","Acme Corp","Gaborone"}, {"2","SAVINGS","SAV-002","800.00",null,null},
                {"2","INVESTMENT","INV-002","1000.00",null,null}, {"3","SAVINGS","SAV-003","500.00",null,null},
                {"3","INVESTMENT","INV-003","700.00",null,null}, {"3","CHEQUE","CHK-002","500.00","Botswana Ltd","Maun"},
                {"4","SAVINGS","SAV-004","150.00",null,null}, {"4","CHEQUE","CHK-003","400.00","SmallBiz Pty","Gaborone"}};
        try (PreparedStatement p = c.prepareStatement("INSERT INTO accounts(customer_id,type,account_number,balance,employer_name,employer_address,branch) VALUES(?,?,?,?,?,?,?)")) {
            for (String[] a : accounts) {
                p.setInt(1, Integer.parseInt(a[0])); p.setString(2, a[1]); p.setString(3, a[2]); p.setString(4, a[3]);
                p.setString(5, a[4]); p.setString(6, a[5]); p.setString(7, "Main"); p.executeUpdate();
            }
        }
    }

    private void addUser(PreparedStatement p, String username, String password, String role, Long customerId) throws SQLException {
        p.setString(1, username); p.setString(2, hash(password)); p.setString(3, role);
        if (customerId == null) p.setNull(4, Types.INTEGER); else p.setLong(4, customerId);
        p.executeUpdate();
    }

    private static String hash(String value) {
        try {
            byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
            PBEKeySpec spec = new PBEKeySpec(value.toCharArray(), salt, 120_000, 256);
            byte[] result = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return HexFormat.of().formatHex(salt) + ":" + HexFormat.of().formatHex(result);
        } catch (Exception e) { throw new IllegalStateException("Could not hash password.", e); }
    }

    private static boolean verifyPassword(String password, String encoded) {
        try {
            String[] parts = encoded.split(":", 2);
            if (parts.length != 2) {
                byte[] legacy = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
                return MessageDigest.isEqual(HexFormat.of().formatHex(legacy).getBytes(StandardCharsets.US_ASCII), encoded.getBytes(StandardCharsets.US_ASCII));
            }
            byte[] salt = HexFormat.of().parseHex(parts[0]); byte[] expected = HexFormat.of().parseHex(parts[1]);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, expected.length * 8);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return MessageDigest.isEqual(actual, expected);
        } catch (Exception e) { return false; }
    }

    public BankUser authenticate(String username, String password) {
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement("SELECT username,role,customer_id,password_hash FROM users WHERE username=?")) {
            p.setString(1, username);
            String storedHash, role;
            Long resolvedCustomerId;
            try (ResultSet r = p.executeQuery()) {
                if (!r.next() || !verifyPassword(password, r.getString("password_hash"))) return null;
                storedHash = r.getString("password_hash"); role = r.getString("role");
                long id = r.getLong("customer_id");
                resolvedCustomerId = r.wasNull() ? null : id;
            }
            if (!storedHash.contains(":")) {
                try (PreparedStatement upgrade = c.prepareStatement("UPDATE users SET password_hash=? WHERE username=?")) {
                    upgrade.setString(1, hash(password)); upgrade.setString(2, username); upgrade.executeUpdate();
                }
            }
            return new BankUser(username, role, resolvedCustomerId);
        } catch (SQLException e) { throw new IllegalStateException("Login lookup failed: " + e.getMessage(), e); }
    }

    public List<Account> accountsFor(long customerId) {
        List<Account> result = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement("SELECT * FROM accounts WHERE customer_id=? ORDER BY id")) {
            p.setLong(1, customerId);
            try (ResultSet r = p.executeQuery()) { while (r.next()) result.add(mapAccount(r)); }
            return result;
        } catch (SQLException e) { throw new IllegalStateException("Could not load accounts: " + e.getMessage(), e); }
    }

    public List<Customer> customers() {
        List<Customer> result = new ArrayList<>();
        try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM customers ORDER BY id")) {
            while (r.next()) result.add(new Customer(r.getLong("id"), r.getString("first_name"), r.getString("last_name"), r.getString("address"), r.getString("employer_name"), r.getString("employer_address")));
            return result;
        } catch (SQLException e) { throw new IllegalStateException("Could not load customers: " + e.getMessage(), e); }
    }

    public void registerCustomer(String firstName, String lastName, String address, String employerName,
                                 String employerAddress, String username, String password) throws SQLException {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                long customerId;
                try (PreparedStatement p = c.prepareStatement("INSERT INTO customers(first_name,last_name,address,employer_name,employer_address) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1, firstName); p.setString(2, lastName); p.setString(3, address);
                    p.setString(4, employerName.isBlank() ? null : employerName); p.setString(5, employerAddress.isBlank() ? null : employerAddress);
                    p.executeUpdate(); try (ResultSet r = p.getGeneratedKeys()) { if (!r.next()) throw new SQLException("Customer id was not returned."); customerId = r.getLong(1); }
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO users(username,password_hash,role,customer_id) VALUES(?,?,'CUSTOMER',?)")) {
                    p.setString(1, username); p.setString(2, hash(password)); p.setLong(3, customerId); p.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }

    private Account mapAccount(ResultSet r) throws SQLException {
        long id = r.getLong("id"), customerId = r.getLong("customer_id");
        String no = r.getString("account_number"), type = r.getString("type"), branch = r.getString("branch");
        BigDecimal balance = new BigDecimal(r.getString("balance"));
        return switch (type) {
            case "SAVINGS" -> new SavingsAccount(id, customerId, no, branch, balance);
            case "INVESTMENT" -> new InvestmentAccount(id, customerId, no, branch, balance);
            case "CHEQUE" -> new ChequeAccount(id, customerId, no, branch, balance, r.getString("employer_name"), r.getString("employer_address"));
            default -> throw new SQLException("Unknown account type: " + type);
        };
    }

    public Account account(long id) throws SQLException {
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement("SELECT * FROM accounts WHERE id=?")) {
            p.setLong(1, id); try (ResultSet r = p.executeQuery()) { return r.next() ? mapAccount(r) : null; }
        }
    }

    public Account openAccount(long customerId, String type, String number, String branch, BigDecimal deposit) throws SQLException {
        if (deposit.signum() < 0) throw new IllegalArgumentException("Opening deposit cannot be negative.");
        if ("INVESTMENT".equals(type) && deposit.compareTo(InvestmentAccount.MINIMUM_OPENING_DEPOSIT) < 0)
            throw new IllegalArgumentException("Investment accounts require at least BWP 500.00 to open.");
        String employerName = null, employerAddress = null;
        if ("CHEQUE".equals(type)) {
            try (Connection c = connect(); PreparedStatement p = c.prepareStatement("SELECT employer_name,employer_address FROM customers WHERE id=?")) {
                p.setLong(1, customerId); try (ResultSet r = p.executeQuery()) {
                    if (!r.next() || r.getString(1) == null || r.getString(2) == null) throw new IllegalArgumentException("Customer employment details are required for a cheque account.");
                    employerName = r.getString(1); employerAddress = r.getString(2);
                }
            }
        }
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement("INSERT INTO accounts(customer_id,account_number,type,branch,balance,employer_name,employer_address) VALUES(?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setLong(1, customerId); p.setString(2, number); p.setString(3, type); p.setString(4, branch); p.setString(5, deposit.toPlainString());
            p.setString(6, employerName); p.setString(7, employerAddress); p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { if (!r.next()) throw new SQLException("Account id was not returned."); return account(r.getLong(1)); }
        }
    }

    public void persist(Account account, String transactionType, BigDecimal amount) throws SQLException {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement("UPDATE accounts SET balance=? WHERE id=?")) {
                p.setString(1, account.getBalance().toPlainString()); p.setLong(2, account.getId()); p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement("INSERT INTO transactions(account_id,type,amount,created_at) VALUES(?,?,?,?)")) {
                p.setLong(1, account.getId()); p.setString(2, transactionType); p.setString(3, amount.toPlainString()); p.setString(4, LocalDateTime.now().toString()); p.executeUpdate();
            }
            c.commit();
        }
    }

    public List<BankTransaction> transactions(long accountId) {
        List<BankTransaction> result = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement("SELECT * FROM transactions WHERE account_id=? ORDER BY id DESC")) {
            p.setLong(1, accountId); try (ResultSet r = p.executeQuery()) {
                while (r.next()) result.add(new BankTransaction(r.getLong("id"), accountId, r.getString("type"), new BigDecimal(r.getString("amount")), LocalDateTime.parse(r.getString("created_at"))));
            }
            return result;
        } catch (SQLException e) { throw new IllegalStateException("Could not load transactions: " + e.getMessage(), e); }
    }
}
