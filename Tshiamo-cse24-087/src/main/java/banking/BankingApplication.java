package banking;

import banking.controller.LoginController;
import banking.dao.BankingRepository;
import banking.service.BankingService;
import banking.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BankingApplication extends Application {
    @Override public void start(Stage stage) {
        BankingService service = new BankingService(new BankingRepository());
        LoginView view = new LoginView(stage, new LoginController(service), service);
        stage.setTitle("Banking System | Sign in");
        stage.setMinWidth(480);
        stage.setMinHeight(360);
        stage.setScene(new Scene(view.root(), 520, 390));
        stage.show();
    }
}
