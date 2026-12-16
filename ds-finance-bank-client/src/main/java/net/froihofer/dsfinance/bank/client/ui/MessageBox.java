package net.froihofer.dsfinance.bank.client.ui;

import javafx.scene.control.Label;

/** Grüne Erfolgs-, rote Fehler- oder graue Info-Meldung unter einem Formular. Anfangs unsichtbar. */
public class MessageBox extends Label {

    public MessageBox() {
        getStyleClass().add("message");
        setWrapText(true);
        setMaxWidth(Double.MAX_VALUE);
        clear();
    }

    public void success(String text) {
        show(text, "success");
    }

    public void error(String text) {
        show(text, "error");
    }

    public void info(String text) {
        show(text, "info");
    }

    public void clear() {
        setVisible(false);
        setManaged(false); // nimmt dann auch keinen Platz ein
    }

    private void show(String text, String type) {
        getStyleClass().removeAll("success", "error", "info");
        getStyleClass().add(type);
        setText(text);
        setVisible(true);
        setManaged(true);
    }
}