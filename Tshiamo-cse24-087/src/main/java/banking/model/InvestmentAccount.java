package banking.model;

import java.math.BigDecimal;

public final class InvestmentAccount extends Account implements InterestBearing {
    public static final BigDecimal MINIMUM_OPENING_DEPOSIT = new BigDecimal("500.00");
    public InvestmentAccount(long id, long customerId, String number, String branch, BigDecimal balance) {
        super(id, customerId, number, branch, balance);
    }
    @Override public BigDecimal monthlyInterestRate() { return new BigDecimal("0.05"); }
    @Override public String getType() { return "INVESTMENT"; }
}
