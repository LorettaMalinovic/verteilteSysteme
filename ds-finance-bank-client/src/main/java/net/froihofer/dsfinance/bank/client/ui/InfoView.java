package net.froihofer.dsfinance.bank.client.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import net.froihofer.dsfinance.bank.dto.CustomerDTO;

/**
 * Einfache Textseite für "Dashboard" und "Depot".
 * Das Depot (Aktienanteile, investierter/aktueller Wert) kommt in Teil 3;
 * bis dahin zeigt die Seite den ausgewählten Kunden an.
 */
public class InfoView extends VBox {

    private final Label customerText = Ui.styled(new Label(), "info-text");

    public InfoView(String title, String intro) {
        getStyleClass().addAll("page", "form");

        Label introText = Ui.styled(new Label(intro), "info-text");
        introText.setWrapText(true);
        customerText.setWrapText(true);
        setSelectedCustomer(null);

        getChildren().addAll(Ui.title(title), introText, customerText);
    }

    public void setSelectedCustomer(CustomerDTO customer) {
        customerText.setText(customer == null
                ? "Noch kein Kunde ausgewählt (Kundenverwaltung → „Kunden auswählen“)."
                : "Ausgewählter Kunde: " + customer.getFirstName() + " " + customer.getLastName()
                + ", Kundennummer " + customer.getId());
    }
}