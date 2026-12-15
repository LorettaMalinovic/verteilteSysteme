package net.froihofer.dsfinance.bank.service;

import net.froihofer.dsfinance.bank.entity.Customer;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.util.logging.Logger;

/**
 * Nur für die Demo in Teil 2: legt beim Deployment einen Testkunden an
 * und liest alle Kunden wieder aus der Datenbank. Ergebnis steht im WildFly-Log.
 *
 * Läuft mit der Rolle "employee" (run-as in ejb-jar.xml, deshalb nicht umbenennen).
 * Der Kunde "max" wird nur angelegt, wenn es ihn noch nicht gibt:
 * username ist unique, ein zweites "max" würde beim nächsten Deployment scheitern.
 */
@Singleton
@Startup
public class DemoDataStartup {

    private static final Logger LOG = Logger.getLogger(DemoDataStartup.class.getName());

    @EJB
    private CustomerService customerService;

    @PostConstruct
    public void init() {
        Customer existing = customerService.findByUsername("max");
        if (existing == null) {
            Customer saved = customerService.createCustomer(
                    "Max", "Mustermann", "Musterstraße 10, Wien", "max");
            LOG.info("Gespeichert: " + saved);
        } else {
            LOG.info("Testkunde existiert bereits: " + existing);
        }

        for (Customer c : customerService.findAll()) {
            LOG.info("Aus der Datenbank gelesen: " + c);
        }
    }
}