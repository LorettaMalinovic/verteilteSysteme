package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.*;

/**
 * Kunde der Bank. Die id ist gleichzeitig die Kundennummer.
 * username verknüpft den Kunden mit seinem WildFly-Benutzerkonto.
 */
@Entity
@Table(name = "CUSTOMER")
@NamedQuery(name = "Customer.findAll", query = "SELECT c FROM Customer c ORDER BY c.id")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String address;

    @Column(unique = true)
    private String username;

    protected Customer() {
        // für JPA
    }

    public Customer(String firstName, String lastName, String address, String username) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.username = username;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getAddress() { return address; }
    public String getUsername() { return username; }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setAddress(String address) { this.address = address; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public String toString() {
        return "Customer{id=" + id + ", " + firstName + " " + lastName + ", " + address + "}";
    }
}