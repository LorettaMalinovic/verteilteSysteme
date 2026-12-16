package net.froihofer.dsfinance.bank.client.rest;

import com.fasterxml.jackson.jakarta.rs.json.JacksonJsonProvider;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.froihofer.dsfinance.bank.dto.CustomerCreateRequest;
import net.froihofer.dsfinance.bank.dto.CustomerDTO;
import net.froihofer.dsfinance.bank.dto.StockQuoteDTO;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Zugriff des Mitarbeiter-Clients auf die REST-Schnittstelle des Bankservers.
 *
 * - Protokoll: REST/JSON über HTTP (JAX-RS Client API, Implementierung: Apache CXF).
 * - JSON <-> Java: Jackson, mit den DTOs aus ds-finance-bank-common
 *   (dieselben Klassen verwendet auch der Server).
 * - Login: HTTP Basic Auth; WildFly prüft Benutzer und Rolle (employee).
 *
 * Die Oberfläche (Swing) kennt nur diese Klasse und keine URLs oder HTTP-Details.
 */
public class BankServerClient implements AutoCloseable {

    /**
     * Standard-Adresse. Der context-root "/ds-finance-bank-web" kommt aus der
     * application.xml der EAR (maven-ear-plugin) und hat Vorrang vor jboss-web.xml.
     */
    public static final String DEFAULT_BASE_URL = "http://localhost:8080/ds-finance-bank-web/api";

    private final Client client;
    private final WebTarget api;

    public BankServerClient(String baseUrl, String username, String password) {
        String basicAuth = "Basic " + Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));

        this.client = ClientBuilder.newClient()
                .register(JacksonJsonProvider.class)
                // Login-Daten bei jedem Request mitschicken
                .register((jakarta.ws.rs.client.ClientRequestFilter) request ->
                        request.getHeaders().putSingle(HttpHeaders.AUTHORIZATION, basicAuth));
        this.api = client.target(baseUrl);
    }

    /** GET /auth/me: prüft den Login und liefert Benutzername und Rolle. */
    public Map<String, String> whoAmI() throws BankServerException {
        return call(() -> api.path("auth/me")
                        .request(MediaType.APPLICATION_JSON).get(),
                new GenericType<>() {});
    }

    /** GET /employees/customers?query=... : Suche nach Name oder Kundennummer. */
    public List<CustomerDTO> searchCustomers(String query) throws BankServerException {
        return call(() -> api.path("employees/customers")
                        .queryParam("query", query)
                        .request(MediaType.APPLICATION_JSON).get(),
                new GenericType<>() {});
    }

    /** POST /employees/customers: legt einen Kunden an; der Server vergibt die Kundennummer. */
    public CustomerDTO createCustomer(String firstName, String lastName, String address)
            throws BankServerException {
        CustomerCreateRequest request = new CustomerCreateRequest();
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setAddress(address);

        return call(() -> api.path("employees/customers")
                        .request(MediaType.APPLICATION_JSON)
                        .post(Entity.json(request)),
                new GenericType<>() {});
    }

    /** GET /stocks?query=... : der Server fragt die Börse per SOAP ab. */
    public List<StockQuoteDTO> findStocks(String query) throws BankServerException {
        return call(() -> api.path("stocks")
                        .queryParam("query", query)
                        .request(MediaType.APPLICATION_JSON).get(),
                new GenericType<>() {});
    }

    @Override
    public void close() {
        client.close();
    }

    // ---------------------------------------------------------------------

    private interface Request {
        Response send();
    }

    /** Schickt den Request ab und macht aus Fehlern eine verständliche Meldung. */
    private <T> T call(Request request, GenericType<T> type) throws BankServerException {
        Response response;
        try {
            response = request.send();
        } catch (ProcessingException e) {
            throw new BankServerException(
                    "Bankserver nicht erreichbar. Läuft WildFly und ist die EAR deployt?", e);
        }

        try (response) {
            int status = response.getStatus();
            if (status >= 200 && status < 300) {
                return response.readEntity(type);
            }
            throw new BankServerException(status, errorMessage(status, response));
        }
    }

    private static String errorMessage(int status, Response response) {
        switch (status) {
            case 401:
                return "Anmeldung fehlgeschlagen: Benutzername oder Passwort falsch.";
            case 403:
                return "Keine Berechtigung: Dieser Benutzer hat nicht die Rolle employee.";
            case 404:
                return "Adresse am Server nicht gefunden (404). Stimmt die Server-URL?";
            default:
                String text = response.hasEntity() ? response.readEntity(String.class) : "";
                // Server-Meldungen (400, 409, 502) sind kurzer Text; HTML-Fehlerseiten nicht anzeigen
                if (text.isBlank() || text.length() > 300 || text.trim().startsWith("<")) {
                    return "Fehler am Bankserver (HTTP " + status + ").";
                }
                return text.trim();
        }
    }
}