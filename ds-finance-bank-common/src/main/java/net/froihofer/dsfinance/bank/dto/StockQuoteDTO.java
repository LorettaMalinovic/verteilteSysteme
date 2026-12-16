package net.froihofer.dsfinance.bank.dto;

import java.math.BigDecimal;

/** Aktienkurs, den die Bank an die Clients weitergibt. */
public class StockQuoteDTO {

    private String symbol;
    private String companyName;
    private BigDecimal lastTradePrice;
    private String lastTradeTime;
    private Long marketCapitalization;
    private String stockExchange;

    public StockQuoteDTO() {
        // für JSON
    }

    public StockQuoteDTO(String symbol, String companyName, BigDecimal lastTradePrice,
                         String lastTradeTime, Long marketCapitalization, String stockExchange) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.lastTradePrice = lastTradePrice;
        this.lastTradeTime = lastTradeTime;
        this.marketCapitalization = marketCapitalization;
        this.stockExchange = stockExchange;
    }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public BigDecimal getLastTradePrice() { return lastTradePrice; }
    public void setLastTradePrice(BigDecimal lastTradePrice) { this.lastTradePrice = lastTradePrice; }

    public String getLastTradeTime() { return lastTradeTime; }
    public void setLastTradeTime(String lastTradeTime) { this.lastTradeTime = lastTradeTime; }

    public Long getMarketCapitalization() { return marketCapitalization; }
    public void setMarketCapitalization(Long marketCapitalization) { this.marketCapitalization = marketCapitalization; }

    public String getStockExchange() { return stockExchange; }
    public void setStockExchange(String stockExchange) { this.stockExchange = stockExchange; }
}
