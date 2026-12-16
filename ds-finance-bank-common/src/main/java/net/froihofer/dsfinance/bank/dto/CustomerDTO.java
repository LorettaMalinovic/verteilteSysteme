
package net.froihofer.dsfinance.bank.dto;

/**
 * Kundendaten, die der Bankserver als JSON zurückgibt.
 */
public class CustomerDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String address;
    private String username;

    public CustomerDTO() {
    }

    public CustomerDTO(Long id, String firstName,
                       String lastName, String address,
                       String username) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
