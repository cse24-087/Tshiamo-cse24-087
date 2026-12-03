package banking.service;

import banking.dao.BankingRepository;
import banking.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** Application use cases; no JavaFX or SQL belongs in this class. */
public class BankingService {
    private final BankingRepository repository;
    public BankingService(BankingRepository repository) { this.repository = repository; }
    public BankUser login(String username, String password) { return repository.authenticate(username.trim(), password); }
    public List<Account> accounts(long customerId) { return repository.accountsFor(customerId); }
    public List<Customer> customers() { return repository.customers(); }
    public void registerCustomer(String firstName, String lastName, String address, String employerName,
                                 String employerAddress, String username, String password) {
        if (firstName.isBlank() || lastName.isBlank() || address.isBlank() || username.isBlank() || password.length() < 4)
            throw new IllegalArgumentException("Enter name, address, username, and a password of at least four characters.");
        if (employerName.isBlank() != employerAddress.isBlank())
            throw new IllegalArgumentException("Enter both employer name and address, or leave both blank.");
        try { repository.registerCustomer(firstName.trim(), lastName.trim(), address.trim(), employerName.trim(), employerAddress.trim(), username.trim(), password); }
        catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) throw new IllegalArgumentException("That username is already taken.");
            throw new IllegalStateException("Registration could not be saved: " + e.getMessage(), e);
        }
    }

    public void deposit(long accountId, BigDecimal amount) {
        update(accountId, "DEPOSIT", amount, Account::deposit);
    }
    public void withdraw(long accountId, BigDecimal amount) {
        update(accountId, "WITHDRAWAL", amount, Account::withdraw);
    }
    private void update(long id, String type, BigDecimal amount, AccountMutation action) {
        try {
            Account account = repository.account(id);
            if (account == null) throw new IllegalArgumentException("Account not found.");
            action.apply(account, amount);
            repository.persist(account, type, amount);
        } catch (SQLException e) { throw new IllegalStateException("Transaction could not be saved: " + e.getMessage(), e); }
    }
    public Account openAccount(long customerId, String type, String accountNumber, BigDecimal deposit) {
        try { return repository.openAccount(customerId, type, accountNumber, "Main", deposit); }
        catch (SQLException e) { throw new IllegalStateException("Account could not be opened: " + e.getMessage(), e); }
    }
    public void applyInterest(long accountId) {
        try {
            Account account = repository.account(accountId);
            if (account == null) throw new IllegalArgumentException("Account not found.");
            if (!(account instanceof InterestBearing)) throw new IllegalArgumentException("This account does not earn interest.");
            BigDecimal interest = account.applyMonthlyInterest();
            repository.persist(account, "INTEREST", interest);
        } catch (SQLException e) { throw new IllegalStateException("Interest could not be saved: " + e.getMessage(), e); }
    }
    public List<BankTransaction> history(long accountId) { return repository.transactions(accountId); }
    @FunctionalInterface private interface AccountMutation { void apply(Account account, BigDecimal amount); }
}
