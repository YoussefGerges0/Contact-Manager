package model;
import model.MyObservable;
import model.MyObserver;

import java.io.*;
import java.util.*;

public class GroupManager implements Serializable, MyObservable {
    private static final long serialVersionUID = 1L;

    private TreeSet<Group> groups;


    private transient List<MyObserver> observers;

    public GroupManager() {
        groups = new TreeSet<>();
        observers = new ArrayList<>();
    }

    public boolean addGroup(Group group) {
        boolean added = groups.add(group);
        if (added) {
            notifyObservers();
            writeGroups();
        }
        return added;
    }
    public void triggerUpdate() {
        notifyObservers();
    }

    public boolean removeGroup(Group group) {
        boolean removed = groups.remove(group);
        if (removed) {
            notifyObservers();
            writeGroups();
        }
        return removed;
    }

    public TreeSet<Group> getGroupSET() {
        return new TreeSet<>(groups);
    }

    @Override
    public void addObserver(MyObserver observer) {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        observers.add(observer);
    }

    @Override
    public void removeObserver(MyObserver observer) {
        if (observers != null) {
            observers.remove(observer);
        }
    }

    @Override
    public void notifyObservers() {
        if (observers != null) {
            for (MyObserver observer : observers) {
                observer.update();
            }
        }
    }

    public void writeGroups() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("groups.dat"))) {
            out.writeObject(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void readGroups() {
        File file = new File("groups.dat");
        if (!file.exists()) return;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            GroupManager loaded = (GroupManager) in.readObject();
            this.groups = loaded.groups;
            this.observers = new ArrayList<>(); // re-init transient
            notifyObservers();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();
        observers = new ArrayList<>();
    }
}
