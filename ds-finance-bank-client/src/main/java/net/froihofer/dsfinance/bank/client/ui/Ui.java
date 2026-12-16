package net.froihofer.dsfinance.bank.client.ui;

import javafx.concurrent.Task;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.shape.SVGPath;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Kleine Bausteine, die alle Seiten verwenden. Das Aussehen steht in bank.css,
 * hier werden nur die passenden CSS-Klassen gesetzt.
 */
public final class Ui {

    private Ui() {
    }

    public static Label title(String text) {
        return styled(new Label(text), "title");
    }

    public static Label fieldLabel(String text) {
        return styled(new Label(text), "field-label");
    }

    /** Blauer Hauptbutton über die volle Breite ("Kunden anlegen", "Suchen"). */
    public static Button primaryButton(String text) {
        Button button = styled(new Button(text), "primary");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    /** Hellgrauer Nebenbutton ("Kunden auswählen"). */
    public static Button secondaryButton(String text) {
        Button button = styled(new Button(text), "secondary");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    /** Suchfeld mit Lupe links, wie im Mockup. Liefert den Rahmen; das Textfeld steckt darin. */
    public static HBox searchBox(TextField field) {
        SVGPath lens = new SVGPath();
        lens.setContent("M6.5 1a5.5 5.5 0 0 1 4.38 8.83l3.65 3.64-1.06 1.06-3.64-3.65A5.5 5.5 0 1 1 6.5 1z"
                + "m0 1.5a4 4 0 1 0 0 8 4 4 0 0 0 0-8z");
        lens.getStyleClass().add("search-icon");

        field.getStyleClass().add("search-field");
        HBox.setHgrow(field, Priority.ALWAYS);

        HBox box = new HBox(8, lens, field);
        box.getStyleClass().add("search-box");
        box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        // Rahmen blau färben, solange man im Feld tippt
        field.focusedProperty().addListener((obs, old, focused) ->
                box.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("focused"), focused));
        return box;
    }

    public static <T extends javafx.scene.Node> T styled(T node, String... styleClasses) {
        node.getStyleClass().addAll(styleClasses);
        return node;
    }

    /**
     * Führt einen Serveraufruf in einem Hintergrund-Thread aus (javafx.concurrent.Task),
     * damit das Fenster nicht einfriert. onSuccess/onError laufen danach wieder im JavaFX-Thread.
     */
    public static <T> void runAsync(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
        task.setOnFailed(e -> onError.accept(task.getException()));

        Thread thread = new Thread(task, "bank-server-call");
        thread.setDaemon(true); // beendet sich mit dem Programm
        thread.start();
    }
}