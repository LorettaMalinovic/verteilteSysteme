package net.froihofer.dsfinance.bank.rest;

import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import net.froihofer.dsfinance.bank.entity.Customer;
import net.froihofer.dsfinance.bank.security.CurrentUserService;

/** Login-Endpunkte für beide Clients. */
@Path("/auth/me")
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    @EJB
    private CurrentUserService currentUserService;

    /** Login-Prüfung: liefert Benutzername und Rolle. */
    @GET
    public UserInfo me() {
        return new UserInfo(
                currentUserService.getUsername(),
                currentUserService.isEmployee() ? "employee" : "customer");
    }

    /** Eigene Kundendaten. Die Kundennummer bestimmt der Server. */
    @GET
    @Path("/customer")
    public Customer myCustomer() {
        Customer customer = currentUserService.getCurrentCustomer();
        if (customer == null) {
            throw new NotFoundException("Zu diesem Login ist kein Kunde angelegt.");
        }
        return customer;
    }

    public static class UserInfo {
        private final String username;
        private final String role;

        public UserInfo(String username, String role) {
            this.username = username;
            this.role = role;
        }

        public String getUsername() { return username; }
        public String getRole() { return role; }
    }
}