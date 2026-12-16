
package net.froihofer.dsfinance.bank.dto;

/**
 * Daten, die ein Mitarbeiter zum Anlegen eines Kunden sendet.
 */
public class CustomerCreateRequest {

    private String firstName;
    private String lastName;
    private String address;
    private String username;

    public CustomerCreateRequest() {
        // Für die JSON-Deserialisierung
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
