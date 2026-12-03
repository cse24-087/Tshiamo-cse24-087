package banking.model;

import java.math.BigDecimal;

public final class ChequeAccount extends Account {
    private final String employerName;
    private final String employerAddress;
    public ChequeAccount(long id, long customerId, String number, String branch, BigDecimal balance,
                         String employerName, String employerAddress) {
        super(id, customerId, number, branch, balance);
        if (employerName == null || employerName.isBlank() || employerAddress == null || employerAddress.isBlank())
            throw new IllegalArgumentException("Employment details are required for a cheque account.");
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }
    public String getEmployerName() { return employerName; }
    public String getEmployerAddress() { return employerAddress; }
    @Override public String getType() { return "CHEQUE"; }
}
