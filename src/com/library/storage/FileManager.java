package com.library.storage;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Loan;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * FileManager - Data Access Layer.
 * Handles all reading and writing of books, members, and loans
 * to/from CSV text files.
 */
public class FileManager {

    // Paths to data files (relative to project root)
    private static final String BOOKS_FILE   = "data/books.txt";
    private static final String MEMBERS_FILE = "data/members.txt";
    private static final String LOANS_FILE   = "data/loans.txt";

    // =====================================================================
    //  BOOK FILE OPERATIONS
    // =====================================================================

    /** Read all books from books.txt */
    public List<Book> readBooks() {
        List<Book> books = new ArrayList<>();
        File file = new File(BOOKS_FILE);
        if (!file.exists()) return books;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Book book = Book.fromFileString(line);
                    if (book != null) books.add(book);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading books file: " + e.getMessage());
        }
        return books;
    }

    /** Write all books to books.txt (overwrites existing file) */
    public void writeBooks(List<Book> books) {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(BOOKS_FILE), StandardCharsets.UTF_8))) {
            for (Book book : books) {
                writer.println(book.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error writing books file: " + e.getMessage());
        }
    }

    // =====================================================================
    //  MEMBER FILE OPERATIONS
    // =====================================================================

    /** Read all members from members.txt */
    public List<Member> readMembers() {
        List<Member> members = new ArrayList<>();
        File file = new File(MEMBERS_FILE);
        if (!file.exists()) return members;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Member member = Member.fromFileString(line);
                    if (member != null) members.add(member);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading members file: " + e.getMessage());
        }
        return members;
    }

    /** Write all members to members.txt (overwrites existing file) */
    public void writeMembers(List<Member> members) {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(MEMBERS_FILE), StandardCharsets.UTF_8))) {
            for (Member member : members) {
                writer.println(member.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error writing members file: " + e.getMessage());
        }
    }

    // =====================================================================
    //  LOAN FILE OPERATIONS
    // =====================================================================

    /** Read all loans from loans.txt */
    public List<Loan> readLoans() {
        List<Loan> loans = new ArrayList<>();
        File file = new File(LOANS_FILE);
        if (!file.exists()) return loans;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Loan loan = Loan.fromFileString(line);
                    if (loan != null) loans.add(loan);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading loans file: " + e.getMessage());
        }
        return loans;
    }

    /** Write all loans to loans.txt (overwrites existing file) */
    public void writeLoans(List<Loan> loans) {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(LOANS_FILE), StandardCharsets.UTF_8))) {
            for (Loan loan : loans) {
                writer.println(loan.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error writing loans file: " + e.getMessage());
        }
    }

    // =====================================================================
    //  ENSURE DATA DIRECTORY EXISTS
    // =====================================================================

    /** Ensure the data directory and files exist before reading/writing */
    public void ensureDataDirectory() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }
}
