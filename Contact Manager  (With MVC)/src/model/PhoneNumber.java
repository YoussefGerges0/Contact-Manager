package model;

import java.io.Serializable;

public class PhoneNumber implements Comparable<PhoneNumber>, Serializable {
    private static final long serialVersionUID = 1L;

    private String number;
    private String type;

    public PhoneNumber(String number, String type) {
        this.number = number;
        this.type = type;
    }


    public String getNumber() {
        return number;
    }

    public String getType() {
        return type;
    }


    @Override
    public int compareTo(PhoneNumber other) {
        int cmp = this.number.compareTo(other.number);
        if (cmp != 0) {
            return cmp;
        }
        return this.type.compareTo(other.type);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PhoneNumber)) return false;
        PhoneNumber other = (PhoneNumber) o;
        return number.equals(other.number) && type.equals(other.type);
    }

    @Override
    public int hashCode() {
        return number.hashCode() * 31 + type.hashCode();
    }


    @Override
    public String toString() {
        return type + ": " + number;
    }
}
