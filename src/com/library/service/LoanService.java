package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.InvalidInputException;
import com.library.exception.RecordNotFoundException;
import com.library.model.Loan;
import com.library.model.Loan.Status;
import com.library.storage.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * LoanService - Business Logic Layer for loan operations.
 * Handles issuing books, returning books, and loan queries.
 */
public class LoanService {

    private final FileManager fileManager;
    private final BookService bookService;
    private List<Loan> loans;

    public LoanService(FileManager fileManager, BookService bookService) {
        this.fileManager = fileManager;
        this.bookService = bookService;
        this.loans = fileManager.readLoans();
    }

    /** Reload loans from file */
    public void reload() {
        this.loans = fileManager.readLoans();
    }

    /** Get all loans */
    public List<Loan> getAllLoans() {
        return new ArrayList<>(loans);
    }

    /**
     * Issue a book to a member.
     * Validates: book must exist, book must be available, member must exist.
     * Creates a new loan and sets book to unavailable.
     */
    public Loan issueBook(String bookId, String memberId,
                          BookService bookSvc, MemberService memberSvc)
            throws RecordNotFoundException, BookNotAvailableException,
                   InvalidInputException {

        // Validate book exists
        if (bookSvc.findById(bookId) == null) {
            throw new RecordNotFoundException(
                "Book ID '" + bookId + "' not found.");
        }
        // Validate member exists
        if (memberSvc.findById(memberId) == null) {
            throw new RecordNotFoundException(
                "Member ID '" + memberId + "' not found.");
        }
        // Check book availability
        if (!bookSvc.findById(bookId).isAvailable()) {
            throw new BookNotAvailableException(
                "Book '" + bookId + "' is currently not available.");
        }

        // Generate new loan ID
        String loanId = generateLoanId();
        String issueDate = LocalDate.now().toString();

        Loan loan = new Loan(loanId, bookId, memberId, issueDate, "", Status.Issued);
        loans.add(loan);
        fileManager.writeLoans(loans);

        // Mark book as unavailable
        bookSvc.setAvailability(bookId, false);

        return loan;
    }

    /**
     * Return a book by loan ID.
     * Updates loan status to Returned, sets book back to available.
     */
    public void returnBook(String loanId, BookService bookSvc)
            throws RecordNotFoundException {
        Loan loan = findById(loanId);
        if (loan == null) {
            throw new RecordNotFoundException(
                "Loan ID '" + loanId + "' not found.");
        }
        if (loan.getStatus() == Status.Returned) {
            throw new RecordNotFoundException(
                "Loan '" + loanId + "' has already been returned.");
        }

        loan.setReturnDate(LocalDate.now().toString());
        loan.setStatus(Status.Returned);
        fileManager.writeLoans(loans);

        // Mark book as available again
        try {
            bookSvc.setAvailability(loan.getBookId(), true);
        } catch (RecordNotFoundException e) {
            // Book may have been deleted - ignore
        }
    }

    /**
     * Find a loan by exact loan ID.
     */
    public Loan findById(String loanId) {
        return loans.stream()
            .filter(l -> l.getLoanId().equalsIgnoreCase(loanId))
            .findFirst()
            .orElse(null);
    }

    /**
     * Search loans by keyword (loan ID, book ID, or member ID).
     */
    public List<Loan> search(String keyword) {
        String kw = keyword.toLowerCase();
        return loans.stream()
            .filter(l -> l.getLoanId().toLowerCase().contains(kw)
                      || l.getBookId().toLowerCase().contains(kw)
                      || l.getMemberId().toLowerCase().contains(kw))
            .collect(Collectors.toList());
    }

    /**
     * Get all active (Issued) loans.
     */
    public List<Loan> getActiveLoans() {
        return loans.stream()
            .filter(l -> l.getStatus() == Status.Issued)
            .collect(Collectors.toList());
    }

    /**
     * Check if a member has any active loans.
     */
    public boolean hasActiveLoan(String memberId) {
        return loans.stream()
            .anyMatch(l -> l.getMemberId().equalsIgnoreCase(memberId)
                        && l.getStatus() == Status.Issued);
    }

    /** Count active (Issued) loans */
    public long countActiveLoans() {
        return loans.stream().filter(l -> l.getStatus() == Status.Issued).count();
    }

    /** Count returned loans */
    public long countReturnedLoans() {
        return loans.stream().filter(l -> l.getStatus() == Status.Returned).count();
    }

    /**
     * Generate a new unique loan ID (L001, L002, ...).
     */
    private String generateLoanId() {
        int max = 0;
        for (Loan l : loans) {
            String id = l.getLoanId();
            if (id.matches("L\\d+")) {
                int num = Integer.parseInt(id.substring(1));
                if (num > max) max = num;
            }
        }
        return String.format("L%03d", max + 1);
    }
}
