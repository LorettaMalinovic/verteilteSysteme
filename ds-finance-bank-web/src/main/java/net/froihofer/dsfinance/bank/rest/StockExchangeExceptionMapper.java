package net.froihofer.dsfinance.bank.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import net.froihofer.dsfinance.bank.trading.StockExchangeException;

/** Fehler der Börse: Client bekommt 502 statt 500. */
@Provider
public class StockExchangeExceptionMapper implements ExceptionMapper<StockExchangeException> {

    @Override
    public Response toResponse(StockExchangeException e) {
        return Response.status(Response.Status.BAD_GATEWAY)
                .type(MediaType.TEXT_PLAIN_TYPE.withCharset("UTF-8"))
                .entity(e.getMessage())
                .build();
    }
}
