package net.froihofer.dsfinance.bank.trading;

import jakarta.ejb.ApplicationException;

// Fehler bei der Kommunikation mit der Börse, Datenbank-Transaktion wird zurückgerollt
@ApplicationException(rollback = true)
public class StockExchangeException extends RuntimeException {

    public StockExchangeException(String message) {
        super(message);
    }

    public StockExchangeException(String message, Throwable cause) {
        super(message, cause);
    }
}
