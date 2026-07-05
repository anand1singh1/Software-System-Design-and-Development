package com.library.model;

/**
 * Member class - extends User.
 * Demonstrates inheritance and encapsulation (OOP principles).
 * Represents a library member who can borrow books.
 */
public class Member extends User {

    // Private fields in addition to inherited ones (encapsulation)
    private String memberId;
    private String phone;

    // Constructor calls super to set name/email
    public Member(String memberId, String name, String email, String phone) {
        super(name, email);
        this.memberId = memberId;
        this.phone    = phone;
    }

    // --- Getters ---
    public String getMemberId() { return memberId; }
    public String getPhone()    { return phone; }

    // --- Setters ---
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public void setPhone(String phone)       { this.phone = phone; }

    /**
     * Polymorphic implementation of abstract method from User.
     */
    @Override
    public String getUserInfo() {
        return String.format("Member[%s] %s | Email: %s | Phone: %s",
                memberId, name, email, phone);
    }

    /**
     * Serialize to CSV format for file storage.
     */
    public String toFileString() {
        return memberId + "," + name + "," + email + "," + phone;
    }

    /**
     * Deserialize from CSV line (factory method).
     */
    public static Member fromFileString(String line) {
        String[] parts = line.split(",", 4);
        if (parts.length < 4) return null;
        return new Member(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim()
        );
    }

    @Override
    public String toString() {
        return getUserInfo();
    }
}
