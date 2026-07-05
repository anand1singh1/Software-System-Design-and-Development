package com.library.model;

/**
 * Book class - extends LibraryItem.
 * Demonstrates inheritance and encapsulation (OOP principles).
 * Stores book data and provides file serialization support.
 */
public class Book extends LibraryItem {

    // Private fields (encapsulation)
    private String bookId;
    private String title;
    private String author;
    private String category;
    private String isbn;
    private boolean available;

    // Constructor
    public Book(String bookId, String title, String author,
                String category, String isbn, boolean available) {
        this.bookId   = bookId;
        this.title    = title;
        this.author   = author;
        this.category = category;
        this.isbn     = isbn;
        this.available = available;
    }

    // --- Getters ---
    public String getBookId()   { return bookId; }
    public String getTitle()    { return title; }
    public String getAuthor()   { return author; }
    public String getCategory() { return category; }
    public String getIsbn()     { return isbn; }
    public boolean isAvailable(){ return available; }

    // --- Setters ---
    public void setBookId(String bookId)     { this.bookId = bookId; }
    public void setTitle(String title)       { this.title = title; }
    public void setAuthor(String author)     { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setIsbn(String isbn)         { this.isbn = isbn; }
    public void setAvailable(boolean available) { this.available = available; }

    /**
     * Polymorphic implementation of abstract method from LibraryItem.
     */
    @Override
    public String getDisplayInfo() {
        return String.format("Book[%s] '%s' by %s | Category: %s | Available: %s",
                bookId, title, author, category, available ? "Yes" : "No");
    }

    /**
     * Serialize to CSV format for file storage.
     */
    public String toFileString() {
        return bookId + "," + title + "," + author + "," + category + ","
                + isbn + "," + available;
    }

    /**
     * Deserialize from CSV line (factory method).
     */
    public static Book fromFileString(String line) {
        String[] parts = line.split(",", 6);
        if (parts.length < 6) return null;
        return new Book(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            parts[4].trim(),
            Boolean.parseBoolean(parts[5].trim())
        );
    }

    @Override
    public String toString() {
        return getDisplayInfo();
    }
}
