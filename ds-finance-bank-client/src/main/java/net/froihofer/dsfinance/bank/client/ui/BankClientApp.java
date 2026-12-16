package net.froihofer.dsfinance.bank.client.ui;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import net.froihofer.dsfinance.bank.client.rest.BankServerClient;

/**
 * JavaFX-Anwendung: zeigt zuerst den Login und danach das Hauptfenster.
 * Das Aussehen kommt aus bank.css (gleicher Ordner unter src/main/resources).
 */
public class BankClientApp extends Application {
    private Stage stage;
    private BankServerClient server;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        String url = System.getProperty("bank.url", BankServerClient.DEFAULT_BASE_URL);
        String user = System.getProperty("bank.user", "employee");

        LoginView login = new LoginView(url, user, this::showMainWindow);
        stage.setTitle("Trading Service | Mitarbeiter-Login");
        stage.setScene(scene(login, 420, 460));
        stage.setResizable(false);
        stage.show();
    }

    /** Wird nach erfolgreichem Login aufgerufen. */
    private void showMainWindow(BankServerClient server, String username, String serverUrl) {
        this.server = server;
        MainView main = new MainView(server, username, serverUrl);
        stage.setTitle("Trading Service | Mitarbeiter-Client");
        stage.setResizable(true);
        stage.setScene(scene(main, 980, 660));
        stage.setMinWidth(780);
        stage.setMinHeight(540);
        stage.centerOnScreen();
    }

    private Scene scene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        // bank.css liegt direkt in src/main/resources (der "/" am Anfang bedeutet: dort suchen)
        java.net.URL css = BankClientApp.class.getResource("/bank.css");
        if (css == null) {
            System.err.println("bank.css nicht gefunden - liegt sie direkt in src/main/resources?");
        } else {
            scene.getStylesheets().add(css.toExternalForm());
        }
        return scene;
    }

    @Override
    public void stop() {
        if (server != null) {
            server.close();
        }
    }
}