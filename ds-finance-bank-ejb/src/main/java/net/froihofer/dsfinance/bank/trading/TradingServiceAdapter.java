package net.froihofer.dsfinance.bank.trading;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.WebServiceException;

import net.froihofer.dsfinance.bank.dto.StockQuoteDTO;
import net.froihofer.dsfinance.ws.trading.api.PublicStockQuote;
import net.froihofer.dsfinance.ws.trading.api.TradingWSException_Exception;
import net.froihofer.dsfinance.ws.trading.api.TradingWebService;
import net.froihofer.dsfinance.ws.trading.api.TradingWebServiceService;

import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.Map;


@Stateless
@RolesAllowed({"employee", "customer"})
public class TradingServiceAdapter {

    private static final String WSDL_PATH = "/META-INF/wsdl-consumed/TradingService.wsdl";

    private TradingWebService port;

    // Aktien suchen, deren Firmenname den Suchbegriff enthält
    public List<StockQuoteDTO> findStockQuotes(String partOfCompanyName) {
        try {
            return port().findStockQuotesByCompanyName(partOfCompanyName)
                    .stream()
                    .map(TradingServiceAdapter::toDTO)
                    .toList();
        } catch (TradingWSException_Exception e) {
            throw boersenFehler(e);
        } catch (WebServiceException e) {
            throw verbindungsFehler(e);
        }
    }

    // Aktuelle Kurse zu Symbolen, z. B. "AAPL"
    public List<StockQuoteDTO> getStockQuotes(List<String> symbols) {
        try {
            return port().getStockQuotes(symbols)
                    .stream()
                    .map(TradingServiceAdapter::toDTO)
                    .toList();
        } catch (TradingWSException_Exception e) {
            throw boersenFehler(e);
        } catch (WebServiceException e) {
            throw verbindungsFehler(e);
        }
    }

    // Kauf an der Börse, Rückgabe: Preis pro Aktie
    public BigDecimal buy(String symbol, int shares) {
        try {
            return port().buy(symbol, shares);
        } catch (TradingWSException_Exception e) {
            throw boersenFehler(e);
        } catch (WebServiceException e) {
            throw verbindungsFehler(e);
        }
    }

    // Verkauf an der Börse, Rückgabe: Preis pro Aktie
    public BigDecimal sell(String symbol, int shares) {
        try {
            return port().sell(symbol, shares);
        } catch (TradingWSException_Exception e) {
            throw boersenFehler(e);
        } catch (WebServiceException e) {
            throw verbindungsFehler(e);
        }
    }

    // SOAP-Verbindung beim ersten Aufruf aufbauen und Login (HTTP Basic) setzen
    private TradingWebService port() {
        if (port == null) {
            String username = System.getProperty("ds.trading.username");
            String password = System.getProperty("ds.trading.password");
            if (username == null || password == null) {
                throw new StockExchangeException("Zugangsdaten zur Börse fehlen in WildFly.");
            }

            URL wsdl = TradingServiceAdapter.class.getResource(WSDL_PATH);
            TradingWebService newPort = new TradingWebServiceService(wsdl).getTradingWebServicePort();

            Map<String, Object> ctx = ((BindingProvider) newPort).getRequestContext();
            ctx.put(BindingProvider.USERNAME_PROPERTY, username);
            ctx.put(BindingProvider.PASSWORD_PROPERTY, password);
            port = newPort;
        }
        return port;
    }

    // SOAP-Klasse in eigenes DTO umwandeln
    private static StockQuoteDTO toDTO(PublicStockQuote q) {
        return new StockQuoteDTO(
                q.getSymbol(),
                q.getCompanyName(),
                q.getLastTradePrice(),
                q.getLastTradeTime() == null ? null : q.getLastTradeTime().toString(),
                q.getMarketCapitalization(),
                q.getStockExchange());
    }

    // Börse lehnt die Anfrage ab
    private static StockExchangeException boersenFehler(TradingWSException_Exception e) {
        String msg = e.getFaultInfo() != null ? e.getFaultInfo().getMessage() : e.getMessage();
        return new StockExchangeException("Die Börse hat die Anfrage abgelehnt: " + msg, e);
    }


    private static StockExchangeException verbindungsFehler(WebServiceException e) {
        return new StockExchangeException("Die Börse ist nicht erreichbar: " + e.getMessage(), e);
    }
}
