package banking.controller;

import banking.model.*;
import banking.service.BankingService;

import java.math.BigDecimal;
import java.util.List;

public class AccountController {
    private final BankingService service;
    public AccountController(BankingService service) { this.service = service; }
    public List<Account> accounts(long customerId) { return service.accounts(customerId); }
    public List<Customer> customers() { return service.customers(); }
    public void deposit(long id, BigDecimal amount) { service.deposit(id, amount); }
    public void withdraw(long id, BigDecimal amount) { service.withdraw(id, amount); }
    public Account open(long customerId, String type, String number, BigDecimal amount) { return service.openAccount(customerId, type, number, amount); }
    public void applyInterest(long id) { service.applyInterest(id); }
    public List<BankTransaction> history(long accountId) { return service.history(accountId); }
}
