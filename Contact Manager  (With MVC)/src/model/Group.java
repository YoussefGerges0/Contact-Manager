package model;

import java.io.Serializable;
import java.util.Objects;
import java.util.TreeSet;

public class Group implements Comparable<Group>, Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private TreeSet<Contact> contactSET;

    public Group(String name, String description) {
        this.name = name;
        this.description = description;
        this.contactSET = new TreeSet<>();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TreeSet<Contact> getContacts() {
        return new TreeSet<>(contactSET);
    }

    public void addContact(Contact contact) {
        contactSET.add(contact);
    }

    public void removeContact(Contact contact) {
        contactSET.remove(contact);
    }

    @Override
    public int compareTo(Group other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Group)) return false;
        Group other = (Group) obj;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return name + " (" + contactSET.size() + " contacts)";
    }
}
