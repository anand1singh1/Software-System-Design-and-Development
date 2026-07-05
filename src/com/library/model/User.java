package com.library.model;

/**
 * Abstract User class.
 * Demonstrates abstraction and serves as a base for Member.
 */
public abstract class User {

    // Protected fields accessible by subclasses (encapsulation)
    protected String name;
    protected String email;

    // Constructor
    public User(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    // Getters
    public String getName()  { return name; }
    public String getEmail() { return email; }

    // Setters
    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    /**
     * Abstract method – each user subclass provides its own display info.
     */
    public abstract String getUserInfo();
}
