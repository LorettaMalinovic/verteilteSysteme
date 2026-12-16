package net.froihofer.dsfinance.bank.client.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import net.froihofer.dsfinance.bank.client.rest.BankServerClient;
import net.froihofer.dsfinance.bank.dto.CustomerDTO;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Hauptfenster des Mitarbeiter-Clients:
 * dunkle Kopfzeile, Menüleiste mit vier Seiten, darunter die aktive Seite.
 */
public class MainView extends BorderPane {

    private static final String DASHBOARD = "Dashboard";
    private static final String CUSTOMERS = "Kundenverwaltung";
    private static final String TRADING = "Aktienhandel";
    private static final String DEPOT = "Depot";

    private final Map<String, Node> pages = new LinkedHashMap<>();
    private final Map<String, Label> navItems = new LinkedHashMap<>();
    private final Label selectedLabel = Ui.styled(new Label(), "header-info");

    private final InfoView dashboardView;
    private final StockView stockView;
    private final InfoView depotView;

    public MainView(BankServerClient server, String username, String serverUrl) {
        getStyleClass().add("page-root");

        dashboardView = new InfoView("Willkommen, " + username,
                "Angemeldet als Mitarbeiter am Bankserver " + serverUrl + ".\n"
                        + "Kunden anlegen und suchen unter „Kundenverwaltung“, Aktien suchen unter „Aktienhandel“.");
        stockView = new StockView(server);
        depotView = new InfoView("Depot",
                "Hier werden in Teil 3 die Aktienanteile des ausgewählten Kunden angezeigt "
                        + "(investierter und aktueller Wert pro Firma, Gesamtwert des Depots).");

        pages.put(DASHBOARD, dashboardView);
        pages.put(CUSTOMERS, new CustomerView(server, this::customerSelected));
        pages.put(TRADING, stockView);
        pages.put(DEPOT, depotView);

        setTop(new VBox(buildHeader(username), buildNavigation()));
        showPage(CUSTOMERS); // wie im Mockup: Kundenverwaltung ist geöffnet
    }

    /** Ein Kunde wurde in der Kundenverwaltung ausgewählt: allen Seiten Bescheid geben. */
    private void customerSelected(CustomerDTO customer) {
        selectedLabel.setText("Kunde: " + customer.getFirstName() + " " + customer.getLastName()
                + " (" + customer.getId() + ")");
        stockView.setSelectedCustomer(customer);
        depotView.setSelectedCustomer(customer);
        dashboardView.setSelectedCustomer(customer);
    }

    private void showPage(String name) {
        setCenter(pages.get(name));
        navItems.forEach((n, label) -> {
            label.getStyleClass().remove("active");
            if (n.equals(name)) {
                label.getStyleClass().add("active");
            }
        });
    }

    // ------------------------------------------------------------------ Kopfzeile

    private HBox buildHeader(String username) {
        Label title = Ui.styled(new Label("Trading Service | Mitarbeiter-Client"), "header-title");
        title.setGraphic(icon(
                // Bank: Dach, vier Säulen, Sockel
                "M10 0 20 6H0z M0 7h20v2H0z M2 10h2v6H2z M7 10h2v6H7z M11 10h2v6h-2z M16 10h2v6h-2z M0 17h20v2H0z"));
        title.setGraphicTextGap(10);

        Label user = new Label();
        user.setGraphic(icon(
                // Kreis mit Person
                "M10 0a10 10 0 1 1 0 20 10 10 0 0 1 0-20zm0 1.6a8.4 8.4 0 0 0-6.3 14"
                        + "c1.4-2 3.7-3.1 6.3-3.1s4.9 1.1 6.3 3.1A8.4 8.4 0 0 0 10 1.6z"
                        + "M10 4a3.3 3.3 0 1 1 0 6.6A3.3 3.3 0 0 1 10 4z"));
        Tooltip.install(user, new Tooltip("Angemeldet als " + username));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(14, title, spacer, selectedLabel, user);
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private static SVGPath icon(String path) {
        SVGPath svg = new SVGPath();
        svg.setContent(path);
        svg.getStyleClass().add("header-icon");
        return svg;
    }

    // ------------------------------------------------------------------ Menüleiste

    private GridPane buildNavigation() {
        // Wie im Mockup: erster Punkt links, letzter rechts, die anderen gleichmäßig dazwischen
        GridPane nav = new GridPane();
        nav.getStyleClass().add("nav");

        String[] names = {DASHBOARD, CUSTOMERS, TRADING, DEPOT};
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            Label item = Ui.styled(new Label(name), "nav-item");
            item.setId("nav-" + name);
            item.setOnMouseClicked(e -> showPage(name));
            navItems.put(name, item);

            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / names.length);
            col.setHalignment(i == 0 ? javafx.geometry.HPos.LEFT
                    : i == names.length - 1 ? javafx.geometry.HPos.RIGHT : javafx.geometry.HPos.CENTER);
            nav.getColumnConstraints().add(col);
            nav.add(item, i, 0);
        }
        return nav;
    }
}
