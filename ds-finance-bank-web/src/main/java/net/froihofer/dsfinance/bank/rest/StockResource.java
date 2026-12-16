package net.froihofer.dsfinance.bank.rest;

import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import net.froihofer.dsfinance.bank.trading.TradingServiceAdapter;

/** Aktiensuche: GET /api/stocks?query=apple */
@Path("/stocks")
@Produces(MediaType.APPLICATION_JSON)
public class StockResource {

    @EJB
    private TradingServiceAdapter tradingAdapter;

    @GET
    public Response findStocks(@QueryParam("query") String query) {
        if (query == null || query.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.TEXT_PLAIN_TYPE.withCharset("UTF-8"))
                    .entity("Bitte einen Suchbegriff angeben, z. B. ?query=apple")
                    .build();
        }
        return Response.ok(tradingAdapter.findStockQuotes(query.trim())).build();
    }
}
