package net.froihofer.dsfinance.bank.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Aktiviert REST unter /api (volle URL: http://localhost:8080/ds-finance-bank-web/api).
 *
 * Absichtlich KEIN getClasses(): Dann findet WildFly alle Klassen mit @Path
 * (EmployeeCustomerResource, StockResource, AuthResource) und @Provider
 * (AccessDeniedMapper, StockExchangeExceptionMapper) automatisch.
 * Wer getClasses() überschreibt, muss jede neue Klasse dort von Hand eintragen.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}