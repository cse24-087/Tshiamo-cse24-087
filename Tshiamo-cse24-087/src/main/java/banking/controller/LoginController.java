package banking.controller;

import banking.model.BankUser;
import banking.service.BankingService;

public class LoginController {
    private final BankingService service;
    public LoginController(BankingService service) { this.service = service; }
    public BankUser authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank())
            throw new IllegalArgumentException("Enter both username and password.");
        BankUser user = service.login(username, password);
        if (user == null) throw new IllegalArgumentException("Invalid username or password.");
        return user;
    }
    public void register(String firstName, String lastName, String address, String employerName,
                         String employerAddress, String username, String password) {
        service.registerCustomer(firstName, lastName, address, employerName, employerAddress, username, password);
    }
}
