
package net.froihofer.dsfinance.bank.rest;

import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import net.froihofer.dsfinance.bank.dto.CustomerCreateRequest;
import net.froihofer.dsfinance.bank.dto.CustomerDTO;
import net.froihofer.dsfinance.bank.entity.Customer;
import net.froihofer.dsfinance.bank.service.CustomerService;

import java.net.URI;
import java.util.List;

/**
 * REST-Schnittstelle für die Kundenverwaltung durch Mitarbeiter.
 *
 * Authentifizierung: HTTP Basic über WildFly.
 * Berechtigung: CustomerService erlaubt nur die Rolle employee.
 */
@Path("/employees/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeCustomerResource {

    @EJB
    private CustomerService customerService;

    @Context
    private UriInfo uriInfo;

    /**
     * GET /api/employees/customers
     * GET /api/employees/customers?query=Max
     *
     * Sucht Kunden nach Name oder Kundennummer.
     * Ohne Suchbegriff werden alle Kunden zurückgegeben.
     */
    @GET
    public List<CustomerDTO> searchCustomers(
            @QueryParam("query") String query) {

        return customerService.searchCustomers(query)
                .stream()
                .map(EmployeeCustomerResource::toDTO)
                .toList();
    }

    /**
     * GET /api/employees/customers/1
     *
     * Gibt einen bestimmten Kunden zurück.
     */
    @GET
    @Path("/{id}")
    public Response getCustomer(@PathParam("id") Long id) {

        if (id == null || id <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Ungültige Kundennummer.")
                    .type(MediaType.TEXT_PLAIN)
                    .build();
        }

        Customer customer = customerService.findById(id);

        if (customer == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Kunde nicht gefunden.")
                    .type(MediaType.TEXT_PLAIN)
                    .build();
        }

        return Response.ok(toDTO(customer)).build();
    }

    /**
     * POST /api/employees/customers
     *
     * Legt einen neuen Kunden in der H2-Datenbank an.
     */
    @POST
    public Response createCustomer(CustomerCreateRequest request) {

        if (request == null
                || isBlank(request.getFirstName())
                || isBlank(request.getLastName())
                || isBlank(request.getAddress())) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Vorname, Nachname und Adresse sind Pflichtfelder.")
                    .type(MediaType.TEXT_PLAIN)
                    .build();
        }

        String firstName = request.getFirstName().trim();
        String lastName = request.getLastName().trim();
        String address = request.getAddress().trim();

        String username = null;

        if (!isBlank(request.getUsername())) {
            username = request.getUsername().trim();

            if (customerService.findByUsername(username) != null) {
                return Response.status(Response.Status.CONFLICT)
                        .entity("Dieser Benutzername ist bereits vergeben.")
                        .type(MediaType.TEXT_PLAIN)
                        .build();
            }
        }

        Customer created = customerService.createCustomer(
                firstName,
                lastName,
                address,
                username
        );

        CustomerDTO result = toDTO(created);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.getId().toString())
                .build();

        return Response.created(location)
                .entity(result)
                .build();
    }

    /**
     * Wandelt eine JPA-Entity in ein REST-Datenobjekt um.
     */
    private static CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getAddress(),
                customer.getUsername()
        );
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
