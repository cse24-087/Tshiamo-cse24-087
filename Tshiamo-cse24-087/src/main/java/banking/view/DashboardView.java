package banking.view;

import banking.controller.AccountController;
import banking.controller.LoginController;
import banking.model.*;
import banking.service.BankingService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;

/** JavaFX boundary. Event handlers delegate use cases to AccountController. */
public class DashboardView {
    private final AccountController controller;
    private final BankUser user;
    private final BorderPane root = new BorderPane();
    private final TableView<Account> table = new TableView<>();
    private final ComboBox<Customer> customerPicker = new ComboBox<>();
    private final Label status = new Label(" ");
    private long selectedCustomer;

    public DashboardView(Stage stage, BankUser user, BankingService service) {
        this.user = user; this.controller = new AccountController(service);
        root.setPadding(new Insets(20)); root.setStyle("-fx-background-color: #f6f8fb;");
        Label title = new Label("Welcome, " + user.username()); title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #163b65;");
        Button logout = new Button("Sign out");
        logout.setOnAction(e -> {
            LoginView login = new LoginView(stage, new LoginController(service), service);
            stage.setTitle("Banking System | Sign in"); stage.setScene(new javafx.scene.Scene(login.root(), 520, 390));
        });
        HBox header = new HBox(12, title, new Region(), logout); HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);
        VBox top = new VBox(12, header);
        if ("EMPLOYEE".equals(user.role())) {
            customerPicker.setItems(FXCollections.observableArrayList(controller.customers()));
            customerPicker.setPromptText("Select a customer");
            customerPicker.setCellFactory(v -> customerCell()); customerPicker.setButtonCell(customerCell());
            customerPicker.setOnAction(e -> { Customer c = customerPicker.getValue(); if (c != null) { selectedCustomer = c.id(); refresh(); } });
            top.getChildren().add(customerPicker);
            if (!customerPicker.getItems().isEmpty()) customerPicker.getSelectionModel().selectFirst();
        } else { selectedCustomer = user.customerId(); }
        root.setTop(top);
        configureTable(); root.setCenter(table);
        Button deposit = new Button("Deposit"), withdraw = new Button("Withdraw"), open = new Button("Open account"), history = new Button("Transaction history");
        deposit.setOnAction(e -> amountDialog("Deposit amount", false));
        withdraw.setOnAction(e -> amountDialog("Withdrawal amount", true));
        open.setOnAction(e -> openDialog());
        history.setOnAction(e -> showHistory());
        HBox actions = new HBox(10, deposit, withdraw, open, history);
        if ("EMPLOYEE".equals(user.role())) {
            Button interest = new Button("Apply account interest"); interest.setOnAction(e -> applyInterest()); actions.getChildren().add(interest);
        }
        status.setStyle("-fx-text-fill: #1769aa;");
        root.setBottom(new VBox(10, actions, status)); BorderPane.setMargin(root.getBottom(), new Insets(16, 0, 0, 0));
        refresh();
    }

    private ListCell<Customer> customerCell() {
        return new ListCell<>() { @Override protected void updateItem(Customer c, boolean empty) { super.updateItem(c, empty); setText(empty || c == null ? null : c.id() + " - " + c.fullName()); } };
    }

    private void configureTable() {
        TableColumn<Account, String> number = new TableColumn<>("Account number"); number.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        TableColumn<Account, String> type = new TableColumn<>("Type"); type.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Account, String> branch = new TableColumn<>("Branch"); branch.setCellValueFactory(new PropertyValueFactory<>("branch"));
        TableColumn<Account, BigDecimal> balance = new TableColumn<>("Balance (BWP)"); balance.setCellValueFactory(new PropertyValueFactory<>("balance"));
        table.getColumns().addAll(number, type, branch, balance); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private void refresh() {
        if (selectedCustomer <= 0) { table.getItems().clear(); return; }
        try { table.setItems(FXCollections.observableArrayList(controller.accounts(selectedCustomer))); status.setText("Accounts loaded."); }
        catch (RuntimeException ex) { error(ex); }
    }

    private Account chosen() {
        Account account = table.getSelectionModel().getSelectedItem();
        if (account == null) throw new IllegalArgumentException("Select an account first.");
        return account;
    }

    private void amountDialog(String title, boolean withdrawal) {
        try {
            Account account = chosen(); TextInputDialog dialog = new TextInputDialog(); dialog.setTitle(title); dialog.setHeaderText(account.getAccountNumber()); dialog.setContentText("Amount in BWP:");
            dialog.showAndWait().ifPresent(value -> run(() -> {
                BigDecimal amount = new BigDecimal(value.trim());
                if (withdrawal) controller.withdraw(account.getId(), amount); else controller.deposit(account.getId(), amount);
                refresh(); status.setText(withdrawal ? "Withdrawal completed." : "Deposit completed.");
            }));
        } catch (RuntimeException ex) { error(ex); }
    }

    private void openDialog() {
        if (selectedCustomer <= 0) { error(new IllegalArgumentException("Select a customer first.")); return; }
        ChoiceDialog<String> type = new ChoiceDialog<>("SAVINGS", List.of("SAVINGS", "INVESTMENT", "CHEQUE"));
        type.setTitle("Open account"); type.setHeaderText("Choose account type");
        type.showAndWait().ifPresent(selected -> {
            TextInputDialog number = new TextInputDialog(); number.setTitle("Open account"); number.setHeaderText(selected); number.setContentText("Account number:");
            number.showAndWait().ifPresent(accountNo -> {
                TextInputDialog deposit = new TextInputDialog("0.00"); deposit.setTitle("Opening deposit"); deposit.setContentText("Initial amount in BWP:");
                deposit.showAndWait().ifPresent(value -> run(() -> { controller.open(selectedCustomer, selected, accountNo.trim(), new BigDecimal(value.trim())); refresh(); status.setText("Account opened."); }));
            });
        });
    }

    private void applyInterest() {
        try { Account account = chosen(); run(() -> { controller.applyInterest(account.getId()); refresh(); status.setText("Monthly interest applied."); }); }
        catch (RuntimeException ex) { error(ex); }
    }

    private void showHistory() {
        try {
            Account account = chosen(); List<BankTransaction> rows = controller.history(account.getId());
            String text = rows.isEmpty() ? "No transactions recorded." : String.join("\n", rows.stream().map(t -> t.createdAt() + "  " + t.type() + "  BWP " + t.amount()).toList());
            Alert alert = new Alert(Alert.AlertType.INFORMATION, text, ButtonType.OK); alert.setTitle("Transaction history"); alert.setHeaderText(account.getAccountNumber()); alert.showAndWait();
        } catch (RuntimeException ex) { error(ex); }
    }
    private void run(Runnable action) { try { action.run(); } catch (RuntimeException ex) { error(ex); } }
    private void error(RuntimeException ex) { status.setText(ex.getMessage()); status.setStyle("-fx-text-fill: #b42318;"); }
    public Parent root() { return root; }
}
