package model;

import java.io.*;
import java.util.*;

public class ContactManager implements Serializable, MyObservable {

    // Removed transient so the field is initialized normally.
    private TreeSet<Contact> contacts;
    private Comparator<Contact> currentComparator;

    private transient List<MyObserver> observers;

    private final Comparator<Contact> defaultComparator = Comparator
            .comparing(Contact::getLastName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Contact::getFirstName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Contact::getCity, String.CASE_INSENSITIVE_ORDER);

    public ContactManager() {
        observers = new ArrayList<>();
        currentComparator = defaultComparator;
        contacts = new TreeSet<>(currentComparator);
        readContacts();
        if (contacts == null) {
            contacts = new TreeSet<>(currentComparator);
        }
    }

    public void addContact(Contact contact) {
        contacts.add(contact);
        writeContacts();
        notifyObservers();
    }

    public void removeContact(Contact contact) {
        contacts.remove(contact);
        writeContacts();
        notifyObservers();
    }

    public void updateContact(Contact oldContact, Contact newContact) {
        contacts.remove(oldContact);
        contacts.add(newContact);
        writeContacts();
        notifyObservers();
        
    }
    public interface ContactChangeListener {
        void contactsChanged();
    }

    public TreeSet<Contact> getContactSET() {
        return new TreeSet<>(contacts);
    }

    public TreeSet<Contact> sortByFirstName() {
        Comparator<Contact> comp = Comparator
                .comparing(Contact::getFirstName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Contact::getLastName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Contact::getCity, String.CASE_INSENSITIVE_ORDER);
        reSortContacts(comp);
        return getContactSET();
    }

    public TreeSet<Contact> sortByLastName() {
        Comparator<Contact> comp = Comparator
                .comparing(Contact::getLastName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Contact::getFirstName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Contact::getCity, String.CASE_INSENSITIVE_ORDER);
        reSortContacts(comp);
        return getContactSET();
    }

    public TreeSet<Contact> sortByCity() {
        Comparator<Contact> comp = Comparator
                .comparing(Contact::getCity, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Contact::getLastName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Contact::getFirstName, String.CASE_INSENSITIVE_ORDER);
        reSortContacts(comp);
        return getContactSET();
    }

    private void reSortContacts(Comparator<Contact> comparator) {
        currentComparator = comparator;
        TreeSet<Contact> newSet = new TreeSet<>(comparator);
        newSet.addAll(contacts);
        contacts = newSet;
        notifyObservers();
    }

    public TreeSet<Contact> searchContactsTreeSet(String keyword) {
        String lower = keyword.toLowerCase();
        TreeSet<Contact> result = new TreeSet<>(currentComparator);
        for (Contact c : contacts) {
            if (c.getFirstName().toLowerCase().contains(lower) ||
                c.getLastName().toLowerCase().contains(lower) ||
                c.getCity().toLowerCase().contains(lower)) {
                result.add(c);
            }
        }
        return result;
    }

    public TreeSet<Contact> getContacts() {
        return new TreeSet<>(contacts);
    }

    @Override
    public void addObserver(MyObserver observer) {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        observers.add(observer);
    }

    public void removeObserver(MyObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        if (observers != null) {
            for (MyObserver observer : observers) {
                observer.update();
            }
        }
    }


    // === I/O ===

    @SuppressWarnings("unchecked")
    public void readContacts() {
        File file = new File("contacts.dat");
        if (!file.exists()) {
            contacts = new TreeSet<>(defaultComparator);
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                List<Contact> loadedList = (List<Contact>) obj;
                contacts = new TreeSet<>(defaultComparator);
                contacts.addAll(loadedList);
                currentComparator = defaultComparator;
            }
        } catch (IOException | ClassNotFoundException e) {
            contacts = new TreeSet<>(defaultComparator);
            e.printStackTrace();
        }
    }

    public void writeContacts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("contacts.dat"))) {
            oos.writeObject(new ArrayList<>(contacts));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
