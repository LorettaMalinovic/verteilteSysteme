package net.froihofer.dsfinance.bank.client.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import net.froihofer.dsfinance.bank.client.rest.BankServerClient;
import net.froihofer.dsfinance.bank.dto.CustomerDTO;

import java.util.List;
import java.util.function.Consumer;

/**
 * Seite "Kundenverwaltung" (wie im Mockup):
 * links  "Neuen Kunden anlegen" -> POST /api/employees/customers
 * rechts "Kunden suchen"        -> GET  /api/employees/customers?query=...
 */
public class CustomerView extends GridPane {

    private final BankServerClient server;
    private final Consumer<CustomerDTO> onCustomerSelected;

    // linke Spalte
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField addressField = new TextField();
    private final Button createButton = Ui.primaryButton("Kunden anlegen");
    private final MessageBox createMessage = new MessageBox();

    // rechte Spalte
    private final TextField searchField = new TextField();
    private final Button searchButton = Ui.primaryButton("Suchen");
    private final MessageBox searchMessage = new MessageBox();
    private final Label resultsLabel = Ui.fieldLabel("Suchergebnisse");
    private final VBox resultList = new VBox(10);

    private List<CustomerDTO> lastResults = List.of();
    private Long selectedCustomerId;

    public CustomerView(BankServerClient server, Consumer<CustomerDTO> onCustomerSelected) {
        this.server = server;
        this.onCustomerSelected = onCustomerSelected;
        getStyleClass().add("page");
        setHgap(40);

        // zwei gleich breite Spalten
        ColumnConstraints half = new ColumnConstraints();
        half.setPercentWidth(50);
        getColumnConstraints().addAll(half, half);

        add(buildCreateColumn(), 0, 0);
        add(buildSearchColumn(), 1, 0);
    }

    // ------------------------------------------------------------------ Aufbau

    private VBox buildCreateColumn() {
        firstNameField.setId("firstName");
        lastNameField.setId("lastName");
        addressField.setId("address");
        createButton.setId("createCustomer");

        createButton.setOnAction(e -> createCustomer());
        addressField.setOnAction(e -> createCustomer()); // Enter im letzten Feld

        VBox column = new VBox(
                Ui.title("Neuen Kunden anlegen"),
                Ui.fieldLabel("Vorname"), firstNameField,
                Ui.fieldLabel("Nachname"), lastNameField,
                Ui.fieldLabel("Adresse"), addressField,
                createButton, createMessage);
        column.getStyleClass().add("form");
        return column;
    }

    private VBox buildSearchColumn() {
        searchField.setId("customerSearch");
        searchButton.setId("searchCustomer");
        searchButton.setOnAction(e -> searchCustomers());
        searchField.setOnAction(e -> searchCustomers()); // Enter im Suchfeld

        resultsLabel.setVisible(false);

        // Ergebnisliste scrollt, wenn es viele Treffer gibt
        ScrollPane scroll = new ScrollPane(resultList);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox column = new VBox(
                Ui.title("Kunden suchen"),
                Ui.fieldLabel("Name oder Kundennummer"), Ui.searchBox(searchField),
                searchButton, searchMessage, resultsLabel, scroll);
        column.getStyleClass().add("form");
        return column;
    }

    // ------------------------------------------------------------------ Aktionen

    private void createCustomer() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String address = addressField.getText().trim();

        // Pflichtfelder schon im Client prüfen (der Server prüft trotzdem nochmal)
        if (firstName.isEmpty() || lastName.isEmpty() || address.isEmpty()) {
            createMessage.error("Bitte Vorname, Nachname und Adresse ausfüllen.");
            return;
        }

        createButton.setDisable(true);
        createMessage.info("Kunde wird angelegt …");

        Ui.runAsync(
                () -> server.createCustomer(firstName, lastName, address),
                created -> {
                    createButton.setDisable(false);
                    createMessage.success("Kunde erfolgreich angelegt. Kundennummer: " + created.getId());
                    firstNameField.clear();
                    lastNameField.clear();
                    addressField.clear();
                    firstNameField.requestFocus();
                },
                error -> {
                    createButton.setDisable(false);
                    createMessage.error(error.getMessage());
                });
    }

    private void searchCustomers() {
        String query = searchField.getText().trim();
        searchButton.setDisable(true);
        searchMessage.clear();

        Ui.runAsync(
                () -> server.searchCustomers(query),
                customers -> {
                    searchButton.setDisable(false);
                    lastResults = customers;
                    resultsLabel.setVisible(true);
                    if (customers.isEmpty()) {
                        searchMessage.info("Keine Kunden gefunden.");
                    }
                    showResults();
                },
                error -> {
                    searchButton.setDisable(false);
                    lastResults = List.of();
                    resultsLabel.setVisible(false);
                    showResults();
                    searchMessage.error(error.getMessage());
                });
    }

    // ------------------------------------------------------------------ Ergebnisliste

    private void showResults() {
        resultList.getChildren().clear();
        for (CustomerDTO customer : lastResults) {
            resultList.getChildren().add(customerCard(customer));
        }
    }

    private VBox customerCard(CustomerDTO customer) {
        boolean selected = customer.getId().equals(selectedCustomerId);

        Label name = Ui.styled(new Label(customer.getFirstName() + " " + customer.getLastName()), "card-name");
        Label number = Ui.styled(new Label("Kundennummer: " + customer.getId()), "card-text");
        Label address = Ui.styled(new Label(customer.getAddress()), "card-text", "small");

        Button select = selected
                ? Ui.primaryButton("✓ Ausgewählt")
                : Ui.secondaryButton("Kunden auswählen");
        select.getStyleClass().add("small-button");
        select.setOnAction(e -> {
            selectedCustomerId = customer.getId();
            onCustomerSelected.accept(customer);
            showResults(); // neu zeichnen, damit die Auswahl sichtbar wird
        });

        VBox card = new VBox(4, name, number, address, select);
        card.getStyleClass().add("card");
        if (selected) {
            card.getStyleClass().add("selected");
        }
        VBox.setMargin(select, new javafx.geometry.Insets(8, 0, 0, 0));
        return card;
    }
}