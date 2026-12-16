package net.froihofer.dsfinance.bank.client;

import javafx.application.Application;
import net.froihofer.dsfinance.bank.client.ui.BankClientApp;

/**
 * Startpunkt des Mitarbeiter-Clients (JavaFX-Desktop-Anwendung).
 *
 * Diese Klasse erbt absichtlich NICHT von javafx.application.Application:
 * Nur so startet JavaFX auch direkt aus IntelliJ bzw. mit "java -jar",
 * ohne dass man --module-path und --add-modules angeben muss.
 *
 * Ablauf:
 * 1. Login -> GET /api/auth/me prüft Benutzer und Rolle "employee".
 * 2. Hauptfenster mit Kundenverwaltung (REST + JPA am Server)
 *    und Aktienhandel (REST -> Bankserver -> SOAP -> Börse).
 *
 * Optionale Einstellungen beim Start:
 *   -Dbank.url=http://localhost:8080/ds-finance-bank-web/api
 *   -Dbank.user=employee
 */
public class BankClient {

    public static void main(String[] args) {
        Application.launch(BankClientApp.class, args);
    }
}




/*

package net.froihofer.dsfinance.bank.client;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class BankClient {

  private static final String BASE_URL =
          "http://localhost:8080/ds-finance-bank-web/api";

  private static final String USERNAME = "employee";
  private static final String PASSWORD = "employeepass";

  private void run() {
    System.out.println("=== DS Finance Bank Mitarbeiter-Client ===");

    searchCustomers("Max");
  }

  private void searchCustomers(String query) {
    try {
      String encodedQuery = URLEncoder.encode(
              query, StandardCharsets.UTF_8);

      String url = BASE_URL
              + "/employees/customers?query="
              + encodedQuery;

      String credentials = USERNAME + ":" + PASSWORD;
      String encodedCredentials = Base64.getEncoder()
              .encodeToString(credentials.getBytes(
                      StandardCharsets.UTF_8));

      HttpClient httpClient = HttpClient.newHttpClient();

      HttpRequest request = HttpRequest.newBuilder()
              .uri(URI.create(url))
              .header("Authorization", "Basic " + encodedCredentials)
              .header("Accept", "application/json")
              .GET()
              .build();

      HttpResponse<String> response = httpClient.send(
              request,
              HttpResponse.BodyHandlers.ofString());

      System.out.println("HTTP-Status: " + response.statusCode());
      System.out.println("Antwort des Bankservers:");
      System.out.println(response.body());

    } catch (Exception e) {
      System.err.println("Fehler bei der Kundensuche: "
              + e.getMessage());
    }
  }

  public static void main(String[] args) {
    BankClient client = new BankClient();
    client.run();
  }
}
*/




/*package net.froihofer.dsfinance.bank.client;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class BankClient {

  private static final String BASE_URL =
          "http://localhost:8080/ds-finance-bank-web/api";

  private static final String USERNAME = "employee";
  private static final String PASSWORD = "employeepass";

  private final HttpClient httpClient = HttpClient.newHttpClient();

  private String authorization() {
    String credentials = USERNAME + ":" + PASSWORD;
    return "Basic " + Base64.getEncoder()
            .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
  }

  private void run() {
    System.out.println("=== Mitarbeiter-Client ===");

    createCustomer("Anna", "Beispiel",
            "Hauptstraße 15, Wien", "anna.beispiel");

    searchCustomers("Anna");
  }

  private void createCustomer(String firstName, String lastName,
                              String address, String username) {
    try {
      // JSON mit den Kundendaten erstellen
      String json = String.format(
              "{\"firstName\":\"%s\",\"lastName\":\"%s\","
                      + "\"address\":\"%s\",\"username\":\"%s\"}",
              escapeJson(firstName), escapeJson(lastName),
              escapeJson(address), escapeJson(username));

      HttpRequest request = HttpRequest.newBuilder()
              .uri(URI.create(BASE_URL + "/employees/customers"))
              .header("Authorization", authorization())
              .header("Content-Type", "application/json")
              .header("Accept", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(json))
              .build();

      HttpResponse<String> response = httpClient.send(
              request, HttpResponse.BodyHandlers.ofString());

      System.out.println("\n--- Kundenanlage ---");
      System.out.println("Status: " + response.statusCode());
      System.out.println("Antwort: " + response.body());

    } catch (Exception e) {
      System.err.println("Fehler: " + e.getMessage());
    }
  }

  private void searchCustomers(String query) {
    try {
      String encodedQuery = URLEncoder.encode(
              query, StandardCharsets.UTF_8);

      HttpRequest request = HttpRequest.newBuilder()
              .uri(URI.create(BASE_URL
                      + "/employees/customers?query=" + encodedQuery))
              .header("Authorization", authorization())
              .header("Accept", "application/json")
              .GET()
              .build();

      HttpResponse<String> response = httpClient.send(
              request, HttpResponse.BodyHandlers.ofString());

      System.out.println("\n--- Kundensuche ---");
      System.out.println("Status: " + response.statusCode());
      System.out.println("Antwort: " + response.body());

    } catch (Exception e) {
      System.err.println("Fehler: " + e.getMessage());
    }
  }

  private String escapeJson(String value) {
    return value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
  }

  public static void main(String[] args) {
    new BankClient().run();
  }
}*/

