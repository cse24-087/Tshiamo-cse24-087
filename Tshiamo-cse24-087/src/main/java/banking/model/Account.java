package banking.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Account {
    private final long id;
    private final long customerId;
    private final String accountNumber;
    private final String branch;
    private BigDecimal balance;

    protected Account(long id, long customerId, String accountNumber, String branch, BigDecimal balance) {
        this.id = id;
        this.customerId = customerId;
        this.accountNumber = accountNumber;
        this.branch = branch;
        this.balance = money(balance);
        if (this.balance.signum() < 0) throw new IllegalArgumentException("Balance cannot be negative.");
    }

    public void deposit(BigDecimal amount) {
        BigDecimal value = money(amount);
        if (value.signum() <= 0) throw new IllegalArgumentException("Deposit must be greater than zero.");
        balance = balance.add(value);
    }

    public void withdraw(BigDecimal amount) {
        BigDecimal value = money(amount);
        if (value.signum() <= 0) throw new IllegalArgumentException("Withdrawal must be greater than zero.");
        if (balance.compareTo(value) < 0) throw new IllegalArgumentException("Insufficient funds.");
        balance = balance.subtract(value);
    }

    public BigDecimal applyMonthlyInterest() {
        if (!(this instanceof InterestBearing interestBearing)) return BigDecimal.ZERO.setScale(2);
        BigDecimal interest = balance.multiply(interestBearing.monthlyInterestRate()).setScale(2, RoundingMode.HALF_UP);
        balance = balance.add(interest);
        return interest;
    }

    private static BigDecimal money(BigDecimal value) {
        if (value == null) throw new IllegalArgumentException("Amount is required.");
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public long getId() { return id; }
    public long getCustomerId() { return customerId; }
    public String getAccountNumber() { return accountNumber; }
    public String getBranch() { return branch; }
    public BigDecimal getBalance() { return balance; }
    public abstract String getType();
}
