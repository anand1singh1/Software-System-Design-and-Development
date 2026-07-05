package com.library.model;

/**
 * Abstract base class for all library items.
 * Demonstrates abstraction and polymorphism (OOP principle).
 */
public abstract class LibraryItem {

    // Abstract method - must be overridden by subclasses (polymorphism)
    public abstract String getDisplayInfo();

    // Common utility method available to all library items
    public String getSummary() {
        return "Library Item: " + getDisplayInfo();
    }
}
