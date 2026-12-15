package net.froihofer.dsfinance.bank.security;

import jakarta.annotation.Resource;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import net.froihofer.dsfinance.bank.entity.Customer;

/**
 * Beantwortet die Frage "Wer ruft gerade auf?".
 * Die Identität kommt immer aus dem Login, nie aus einem Parameter des Clients.
 */
@Stateless
@RolesAllowed({"employee", "customer"})
public class CurrentUserService {

    @Resource
    private SessionContext sessionContext;

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    public String getUsername() {
        return sessionContext.getCallerPrincipal().getName();
    }

    public boolean isEmployee() {
        return sessionContext.isCallerInRole("employee");
    }

    /** Kunde zum eingeloggten Benutzer, oder null, wenn keiner angelegt ist. */
    @RolesAllowed("customer")
    public Customer getCurrentCustomer() {
        return em.createQuery("SELECT c FROM Customer c WHERE c.username = :username", Customer.class)
                .setParameter("username", getUsername())
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}