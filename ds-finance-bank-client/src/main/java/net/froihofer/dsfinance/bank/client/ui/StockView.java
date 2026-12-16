package net.froihofer.dsfinance.bank.client.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import net.froihofer.dsfinance.bank.client.rest.BankServerClient;
import net.froihofer.dsfinance.bank.dto.CustomerDTO;
import net.froihofer.dsfinance.bank.dto.StockQuoteDTO;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Seite "Aktienhandel": Aktiensuche über GET /api/stocks?query=...
 * Der Bankserver fragt dafür die Börse per SOAP ab (TradingServiceAdapter).
 * Kauf/Verkauf für den ausgewählten Kunden folgt in Teil 3.
 */
public class StockView extends VBox {

    private final BankServerClient server;

    private final TextField searchField = new TextField();
    private final Button searchButton = Ui.primaryButton("Suchen");
    private final MessageBox message = new MessageBox();
    private final Label customerLabel = Ui.fieldLabel("");
    private final ObservableList<StockQuoteDTO> quotes = FXCollections.observableArrayList();

    private final NumberFormat priceFormat = NumberFormat.getCurrencyInstance(Locale.US);

    public StockView(BankServerClient server) {
        this.server = server;
        getStyleClass().addAll("page", "form");

        searchField.setId("stockSearch");
        searchButton.setId("searchStock");
        searchButton.setMaxWidth(Region.USE_PREF_SIZE);
        searchButton.setOnAction(e -> search());
        searchField.setOnAction(e -> search());
        setSelectedCustomer(null);

        HBox searchBox = Ui.searchBox(searchField);
        HBox.setHgrow(searchBox, Priority.ALWAYS);
        HBox searchRow = new HBox(10, searchBox, searchButton);

        TableView<StockQuoteDTO> table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                Ui.title("Aktien suchen"),
                customerLabel,
                Ui.fieldLabel("Firmenname (oder Teil davon), z. B. „Apple“"),
                searchRow, message, table);
    }

    private TableView<StockQuoteDTO> buildTable() {
        TableView<StockQuoteDTO> table = new TableView<>(quotes);
        table.setPlaceholder(new Label("Noch keine Suche."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getColumns().add(column("Symbol", 90, StockQuoteDTO::getSymbol));
        table.getColumns().add(column("Firma", 320, StockQuoteDTO::getCompanyName));
        TableColumn<StockQuoteDTO, String> price = column("Letzter Kurs", 130,
                q -> formatPrice(q.getLastTradePrice()));
        price.setStyle("-fx-alignment: CENTER-RIGHT;");
        table.getColumns().add(price);
        table.getColumns().add(column("Börse", 130, StockQuoteDTO::getStockExchange));
        return table;
    }

    private static TableColumn<StockQuoteDTO, String> column(String title, double width,
                                                             Function<StockQuoteDTO, String> value) {
        TableColumn<StockQuoteDTO, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        return col;
    }

    /** Wird vom Hauptfenster aufgerufen, wenn in der Kundenverwaltung jemand ausgewählt wurde. */
    public void setSelectedCustomer(CustomerDTO customer) {
        customerLabel.setText(customer == null
                ? "Kein Kunde ausgewählt – Kauf/Verkauf für Kunden folgt in Teil 3."
                : "Ausgewählter Kunde: " + customer.getFirstName() + " " + customer.getLastName()
                + " (Kundennummer " + customer.getId() + ") – Kauf/Verkauf folgt in Teil 3.");
    }

    private void search() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            message.error("Bitte einen Firmennamen eingeben.");
            return;
        }
        searchButton.setDisable(true);
        message.info("Börse wird abgefragt …");
        quotes.clear();

        Ui.runAsync(
                () -> server.findStocks(query),
                result -> {
                    searchButton.setDisable(false);
                    showQuotes(result);
                },
                error -> {
                    searchButton.setDisable(false);
                    message.error(error.getMessage());
                });
    }

    private void showQuotes(List<StockQuoteDTO> result) {
        quotes.setAll(result);
        if (result.isEmpty()) {
            message.info("Keine Aktien gefunden.");
        } else {
            message.success(result.size() + " Aktie(n) von der Börse geladen.");
        }
    }

    private String formatPrice(BigDecimal price) {
        return price == null ? "–" : priceFormat.format(price);
    }
}