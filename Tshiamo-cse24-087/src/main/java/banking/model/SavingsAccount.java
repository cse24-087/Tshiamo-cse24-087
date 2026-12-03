package banking.model;

import java.math.BigDecimal;

public final class SavingsAccount extends Account implements InterestBearing {
    public SavingsAccount(long id, long customerId, String number, String branch, BigDecimal balance) {
        super(id, customerId, number, branch, balance);
    }
    @Override public void withdraw(BigDecimal amount) { throw new UnsupportedOperationException("Savings accounts do not allow withdrawals."); }
    @Override public BigDecimal monthlyInterestRate() { return new BigDecimal("0.0005"); }
    @Override public String getType() { return "SAVINGS"; }
}
