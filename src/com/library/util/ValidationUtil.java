package com.library.util;

import com.library.exception.InvalidInputException;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Loan;

/**
 * ValidationUtil - reusable validation methods.
 * Provides static helper methods to validate user input before processing.
 */
public class ValidationUtil {

    // Private constructor - utility class should not be instantiated
    private ValidationUtil() {}

    /**
     * Validates that a string field is not null or blank.
     */
    public static void validateNotEmpty(String value, String fieldName)
            throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
    }

    /**
     * Validates email format using a simple regex.
     * Must contain @ and at least one dot after @.
     */
    public static void validateEmail(String email) throws InvalidInputException {
        validateNotEmpty(email, "Email");
        if (!email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]{2,}$")) {
            throw new InvalidInputException(
                "Invalid email format. Example: user@example.com");
        }
    }

    /**
     * Validates phone number - must be 7 to 15 digits (digits only).
     */
    public static void validatePhone(String phone) throws InvalidInputException {
        validateNotEmpty(phone, "Phone");
        if (!phone.matches("\\d{7,15}")) {
            throw new InvalidInputException(
                "Invalid phone number. Must be 7-15 digits (numbers only).");
        }
    }

    /**
     * Validates ISBN - 10 or 13 digits, digits only.
     */
    public static void validateISBN(String isbn) throws InvalidInputException {
        validateNotEmpty(isbn, "ISBN");
        if (!isbn.matches("\\d{10}|\\d{13}")) {
            throw new InvalidInputException(
                "Invalid ISBN. Must be 10 or 13 digits.");
        }
    }

    /**
     * Validates a Book object - checks all required fields.
     */
    public static void validateBook(Book book) throws InvalidInputException {
        validateNotEmpty(book.getBookId(),   "Book ID");
        validateNotEmpty(book.getTitle(),    "Title");
        validateNotEmpty(book.getAuthor(),   "Author");
        validateNotEmpty(book.getCategory(), "Category");
        validateISBN(book.getIsbn());
    }

    /**
     * Validates a Member object - checks all required fields.
     */
    public static void validateMember(Member member) throws InvalidInputException {
        validateNotEmpty(member.getMemberId(), "Member ID");
        validateNotEmpty(member.getName(),     "Name");
        validateEmail(member.getEmail());
        validatePhone(member.getPhone());
    }

    /**
     * Validates a Loan object - checks all required fields.
     */
    public static void validateLoan(Loan loan) throws InvalidInputException {
        validateNotEmpty(loan.getLoanId(),   "Loan ID");
        validateNotEmpty(loan.getBookId(),   "Book ID");
        validateNotEmpty(loan.getMemberId(), "Member ID");
        validateNotEmpty(loan.getIssueDate(),"Issue Date");
    }
}
