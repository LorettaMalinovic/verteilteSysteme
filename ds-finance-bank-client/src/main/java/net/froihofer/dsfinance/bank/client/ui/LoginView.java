package net.froihofer.dsfinance.bank.client.ui;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import net.froihofer.dsfinance.bank.client.rest.BankServerClient;
import net.froihofer.dsfinance.bank.client.rest.BankServerException;

import java.util.Map;

/**
 * Login. Prüft die Anmeldedaten mit GET /api/auth/me
 * und lässt nur Benutzer mit der Rolle "employee" weiter.
 */
public class LoginView extends BorderPane {

    /** Wird nach erfolgreichem Login aufgerufen. */
    public interface LoginListener {
        void loggedIn(BankServerClient server, String username, String serverUrl);
    }

    private final TextField userField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField urlField = new TextField();
    private final Button loginButton = Ui.primaryButton("Anmelden");
    private final MessageBox message = new MessageBox();
    private final LoginListener listener;

    public LoginView(String defaultUrl, String defaultUser, LoginListener listener) {
        this.listener = listener;
        getStyleClass().add("page-root");

        userField.setText(defaultUser);
        urlField.setText(defaultUrl);
        userField.setId("login-user");
        passwordField.setId("login-password");

        loginButton.setDefaultButton(true); // Enter = Anmelden
        loginButton.setOnAction(e -> login());

        Label title = Ui.styled(new Label("Mitarbeiter-Login"), "header-title");
        HBox header = Ui.styled(new HBox(title), "header");

        VBox form = new VBox(
                Ui.fieldLabel("Benutzername"), userField,
                Ui.fieldLabel("Passwort"), passwordField,
                Ui.fieldLabel("Bankserver"), urlField,
                loginButton, message);
        form.getStyleClass().addAll("page", "form");
        VBox.setMargin(loginButton, new javafx.geometry.Insets(10, 0, 0, 0));

        setTop(header);
        setCenter(form);

        Platform.runLater(() -> (userField.getText().isEmpty() ? userField : passwordField).requestFocus());
    }

    private void login() {
        String url = urlField.getText().trim();
        String user = userField.getText().trim();
        String password = passwordField.getText();
        if (user.isEmpty() || password.isEmpty()) {
            message.error("Bitte Benutzername und Passwort eingeben.");
            return;
        }

        BankServerClient client = new BankServerClient(url, user, password);
        loginButton.setDisable(true);
        message.info("Verbinde mit dem Bankserver …");

        Ui.runAsync(
                client::whoAmI,
                me -> {
                    loginButton.setDisable(false);
                    if (!"employee".equals(roleOf(me))) {
                        client.close();
                        message.error("Dieser Benutzer ist kein Mitarbeiter (Rolle employee fehlt).");
                        return;
                    }
                    listener.loggedIn(client, user, url);
                },
                error -> {
                    loginButton.setDisable(false);
                    client.close();
                    message.error(error instanceof BankServerException
                            ? error.getMessage() : "Unerwarteter Fehler: " + error);
                });
    }

    private static String roleOf(Map<String, String> me) {
        return me == null ? null : me.get("role");
    }
}
