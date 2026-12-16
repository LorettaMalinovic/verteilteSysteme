package net.froihofer.dsfinance.bank.client.rest;

/**
 * Fehler beim Aufruf des Bankservers, mit einer Meldung, die man direkt
 * in der Oberfläche anzeigen kann.
 */
public class BankServerException extends Exception {

    private final int status;

    public BankServerException(int status, String message) {
        super(message);
        this.status = status;
    }

    public BankServerException(String message, Throwable cause) {
        super(message, cause);
        this.status = -1;
    }

    /** HTTP-Status der Antwort, oder -1, wenn der Server nicht erreichbar war. */
    public int getStatus() {
        return status;
    }
}