package net.froihofer.dsfinance.bank.service;

import net.froihofer.dsfinance.bank.entity.Customer;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

/**
 * EJB mit dem Datenbankzugriff für Kunden.
 * Wird später auch von Loris REST-Endpunkt aufgerufen.
 *
 * @RolesAllowed("employee"): Nur Mitarbeiter dürfen Kunden anlegen und suchen.
 */
@Stateless
@RolesAllowed("employee")
public class CustomerService {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    public Customer createCustomer(String firstName, String lastName, String address, String username) {
        Customer customer = new Customer(firstName, lastName, address, username);
        em.persist(customer);   // INSERT; id (Kundennummer) wird vergeben
        return customer;
    }

    public Customer findById(Long id) {
        return em.find(Customer.class, id);
    }

    /** Kunde mit diesem Benutzernamen, oder null, wenn es keinen gibt. */
    public Customer findByUsername(String username) {
        return em.createQuery("SELECT c FROM Customer c WHERE c.username = :username", Customer.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Customer> findAll() {
        return em.createNamedQuery("Customer.findAll", Customer.class).getResultList();
    }

    /**
     * Suche nach Kundennummer oder Name (Vor- oder Nachname, Teilstring, Groß-/Kleinschreibung egal).
     * Passt zu GET /api/employees/customers?query= aus der API-Spezifikation.
     */
    public List<Customer> searchCustomers(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.trim();
        Long idQuery = null;
        try {
            idQuery = Long.valueOf(q);
        } catch (NumberFormatException ignored) {
            // kein Zahlenwert: nur nach Namen suchen
        }
        return em.createQuery(
                        "SELECT c FROM Customer c "
                                + "WHERE c.id = :id "
                                + "OR LOWER(c.firstName) LIKE :name "
                                + "OR LOWER(c.lastName) LIKE :name "
                                + "ORDER BY c.lastName, c.firstName", Customer.class)
                .setParameter("id", idQuery == null ? -1L : idQuery)
                .setParameter("name", "%" + q.toLowerCase() + "%")
                .getResultList();
    }
}