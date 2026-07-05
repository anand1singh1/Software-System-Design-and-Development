package com.library.model;

/**
 * Loan class - represents a book loan record.
 * Stores loanId, bookId, memberId, issueDate, returnDate, and status.
 */
public class Loan {

    public enum Status { Issued, Returned }

    // Private fields (encapsulation)
    private String loanId;
    private String bookId;
    private String memberId;
    private String issueDate;
    private String returnDate;  // empty string if not yet returned
    private Status status;

    // Constructor
    public Loan(String loanId, String bookId, String memberId,
                String issueDate, String returnDate, Status status) {
        this.loanId     = loanId;
        this.bookId     = bookId;
        this.memberId   = memberId;
        this.issueDate  = issueDate;
        this.returnDate = returnDate == null ? "" : returnDate;
        this.status     = status;
    }

    // --- Getters ---
    public String getLoanId()     { return loanId; }
    public String getBookId()     { return bookId; }
    public String getMemberId()   { return memberId; }
    public String getIssueDate()  { return issueDate; }
    public String getReturnDate() { return returnDate; }
    public Status getStatus()     { return status; }

    // --- Setters ---
    public void setLoanId(String loanId)       { this.loanId = loanId; }
    public void setBookId(String bookId)       { this.bookId = bookId; }
    public void setMemberId(String memberId)   { this.memberId = memberId; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate == null ? "" : returnDate; }
    public void setStatus(Status status)       { this.status = status; }

    /**
     * Serialize to CSV format for file storage.
     */
    public String toFileString() {
        return loanId + "," + bookId + "," + memberId + ","
                + issueDate + "," + returnDate + "," + status.name();
    }

    /**
     * Deserialize from CSV line (factory method).
     */
    public static Loan fromFileString(String line) {
        String[] parts = line.split(",", 6);
        if (parts.length < 6) return null;
        Status st;
        try {
            st = Status.valueOf(parts[5].trim());
        } catch (IllegalArgumentException e) {
            st = Status.Issued;
        }
        return new Loan(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            parts[4].trim(),
            st
        );
    }

    @Override
    public String toString() {
        return String.format("Loan[%s] Book:%s Member:%s Issued:%s Returned:%s Status:%s",
                loanId, bookId, memberId, issueDate, returnDate, status.name());
    }
}
