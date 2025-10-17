package model;

import java.io.Serializable;  
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public class Contact implements Comparable<Contact>, Serializable {  // <-- IMPLEMENT Serializable

    private static final long serialVersionUID = 1L;  // <-- ADD serialVersionUID

    private String firstName;
    private String lastName;
    private String city;
    private Set<PhoneNumber> phoneNumberSET = new TreeSet<>();

    public Contact(String firstName, String lastName, String city) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.city = city;
    }


    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getCity() {
        return city;
    }


    public Set<PhoneNumber> getPhoneNumberSET() {
        return Collections.unmodifiableSet(phoneNumberSET);
    }

    public void addPhoneNumber(String regionCode, String phoneOnly) {
        phoneNumberSET.add(new PhoneNumber(regionCode, phoneOnly));
    }

    public void removePhoneNumber(PhoneNumber phoneNumber) {
        phoneNumberSET.remove(phoneNumber);
    }

    // Comparable implementation to sort contacts by lastName, then firstName, then city
    @Override
    public int compareTo(Contact other) {
        int lastCmp = this.lastName.compareToIgnoreCase(other.lastName);
        if (lastCmp != 0) {
            return lastCmp;
        }
        int firstCmp = this.firstName.compareToIgnoreCase(other.firstName);
        if (firstCmp != 0) {
            return firstCmp;
        }
        return this.city.compareToIgnoreCase(other.city);
    }

    // equals and hashCode based on firstName, lastName, and city (case-insensitive)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Contact)) return false;
        Contact other = (Contact) obj;
        return firstName.equalsIgnoreCase(other.firstName)
                && lastName.equalsIgnoreCase(other.lastName)
                && city.equalsIgnoreCase(other.city);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName.toLowerCase(), lastName.toLowerCase(), city.toLowerCase());
    }

 
    @Override
    public String toString() {
        return firstName + " " + lastName + " - " + city;
    }
}
