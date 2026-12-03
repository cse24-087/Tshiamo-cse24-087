package banking;

import javafx.application.Application;

/** Classpath-safe entry point used by IntelliJ's green Run button. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Application.launch(BankingApplication.class, args);
    }
}
