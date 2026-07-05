package com.library.service;

import com.library.exception.DuplicateRecordException;
import com.library.exception.InvalidInputException;
import com.library.exception.RecordNotFoundException;
import com.library.model.Book;
import com.library.storage.FileManager;
import com.library.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BookService - Business Logic Layer for book operations.
 * Handles add, update, delete, search, and retrieval of books.
 */
public class BookService {

    private final FileManager fileManager;
    private List<Book> books;

    public BookService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.books = fileManager.readBooks();
    }

    /** Reload books from file */
    public void reload() {
        this.books = fileManager.readBooks();
    }

    /** Get all books */
    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    /**
     * Add a new book after validation and duplicate check.
     */
    public void addBook(Book book)
            throws InvalidInputException, DuplicateRecordException {
        ValidationUtil.validateBook(book);
        if (findById(book.getBookId()) != null) {
            throw new DuplicateRecordException(
                "Book ID '" + book.getBookId() + "' already exists.");
        }
        books.add(book);
        fileManager.writeBooks(books);
    }

    /**
     * Update an existing book by ID.
     */
    public void updateBook(Book updatedBook)
            throws InvalidInputException, RecordNotFoundException {
        ValidationUtil.validateBook(updatedBook);
        boolean found = false;
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getBookId().equalsIgnoreCase(updatedBook.getBookId())) {
                books.set(i, updatedBook);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new RecordNotFoundException(
                "Book ID '" + updatedBook.getBookId() + "' not found.");
        }
        fileManager.writeBooks(books);
    }

    /**
     * Delete a book by ID.
     */
    public void deleteBook(String bookId) throws RecordNotFoundException {
        Book book = findById(bookId);
        if (book == null) {
            throw new RecordNotFoundException(
                "Book ID '" + bookId + "' not found.");
        }
        books.remove(book);
        fileManager.writeBooks(books);
    }

    /**
     * Find a book by exact ID (case-insensitive).
     */
    public Book findById(String bookId) {
        return books.stream()
            .filter(b -> b.getBookId().equalsIgnoreCase(bookId))
            .findFirst()
            .orElse(null);
    }

    /**
     * Search books by keyword (title, author, category, or ID).
     */
    public List<Book> search(String keyword) {
        String kw = keyword.toLowerCase();
        return books.stream()
            .filter(b -> b.getTitle().toLowerCase().contains(kw)
                      || b.getAuthor().toLowerCase().contains(kw)
                      || b.getCategory().toLowerCase().contains(kw)
                      || b.getBookId().toLowerCase().contains(kw)
                      || b.getIsbn().contains(kw))
            .collect(Collectors.toList());
    }

    /**
     * Set book availability (used by LoanService after issue/return).
     */
    public void setAvailability(String bookId, boolean available)
            throws RecordNotFoundException {
        Book book = findById(bookId);
        if (book == null) {
            throw new RecordNotFoundException(
                "Book ID '" + bookId + "' not found.");
        }
        book.setAvailable(available);
        fileManager.writeBooks(books);
    }

    /** Count total books */
    public int countTotal() { return books.size(); }

    /** Count available books */
    public long countAvailable() {
        return books.stream().filter(Book::isAvailable).count();
    }

    /** Count issued (unavailable) books */
    public long countIssued() {
        return books.stream().filter(b -> !b.isAvailable()).count();
    }
}
