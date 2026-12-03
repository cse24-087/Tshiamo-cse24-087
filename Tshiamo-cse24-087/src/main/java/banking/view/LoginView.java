package banking.view;

import banking.controller.LoginController;
import banking.model.BankUser;
import banking.service.BankingService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginView {
    private final Stage stage;
    private final LoginController controller;
    private final BankingService service;
    private final VBox root = new VBox(14);
    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final Label error = new Label();

    public LoginView(Stage stage, LoginController controller, BankingService service) {
        this.stage = stage; this.controller = controller; this.service = service;
        root.setPadding(new Insets(36)); root.setAlignment(Pos.CENTER); root.setStyle("-fx-background-color: #f2f6fb;");
        Label title = new Label("Banking System"); title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #163b65;");
        Label subtitle = new Label("Sign in to manage your accounts");
        username.setPromptText("Username"); password.setPromptText("Password");
        username.setMaxWidth(300); password.setMaxWidth(300);
        Button login = new Button("Sign in"); login.setDefaultButton(true); login.setStyle("-fx-background-color: #1769aa; -fx-text-fill: white; -fx-font-weight: bold;");
        Button register = new Button("Create customer account");
        login.setOnAction(e -> signIn()); password.setOnAction(e -> signIn());
        register.setOnAction(e -> register());
        error.setStyle("-fx-text-fill: #b42318;");
        root.getChildren().addAll(title, subtitle, username, password, login, register, error);
    }

    private void signIn() {
        try {
            BankUser user = controller.authenticate(username.getText(), password.getText());
            DashboardView dashboard = new DashboardView(stage, user, service);
            stage.setTitle("Banking System | " + user.role());
            stage.setScene(new Scene(dashboard.root(), 940, 620));
        } catch (RuntimeException ex) { error.setText(ex.getMessage()); }
    }

    private void register() {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Customer registration"); dialog.setHeaderText("Create a customer profile");
        ButtonType create = new ButtonType("Create account", ButtonData.OK_DONE); dialog.getDialogPane().getButtonTypes().addAll(create, ButtonType.CANCEL);
        GridPane form = new GridPane(); form.setHgap(10); form.setVgap(8); form.setPadding(new Insets(12));
        TextField first = new TextField(), last = new TextField(), address = new TextField(), employer = new TextField(), employerAddress = new TextField(), user = new TextField();
        PasswordField pass = new PasswordField();
        TextField[] fields = {first,last,address,employer,employerAddress,user};
        String[] labels = {"First name", "Last name", "Address", "Employer (optional)", "Employer address", "Username"};
        for (int i=0;i<fields.length;i++) { form.addRow(i, new Label(labels[i]), fields[i]); }
        form.addRow(fields.length, new Label("Password"), pass);
        dialog.getDialogPane().setContent(form);
        dialog.showAndWait().filter(create::equals).ifPresent(button -> {
            try {
                controller.register(first.getText(), last.getText(), address.getText(), employer.getText(), employerAddress.getText(), user.getText(), pass.getText());
                username.setText(user.getText()); password.clear(); error.setText("Customer registered. Sign in with your new details.");
            } catch (RuntimeException ex) { error.setText(ex.getMessage()); }
        });
    }
    public Parent root() { return root; }
}
