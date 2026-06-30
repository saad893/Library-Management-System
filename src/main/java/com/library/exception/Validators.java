package com.library.validator;

import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;

public class Validators {

    // ── Book ────────────────────────────────────────────────────────────────
    public static void validateBook(Book b) {
        if (b.getTitle() == null || b.getTitle().trim().isEmpty())
            throw new LibraryException("Book title is required.");
        if (b.getIsbn() == null || b.getIsbn().trim().isEmpty())
            throw new LibraryException("ISBN is required.");
        if (!b.getIsbn().matches("[\\d\\-X]+"))
            throw new LibraryException("ISBN must contain only digits, hyphens, or X.");
        if (b.getTotalCopies() < 1)
            throw new LibraryException("Total copies must be at least 1.");
    }

    // ── Member ──────────────────────────────────────────────────────────────
    public static void validateMember(Member m) {
        if (m.getFullName() == null || m.getFullName().trim().isEmpty())
            throw new LibraryException("Member full name is required.");
        if (m.getEmail() == null || !m.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new LibraryException("A valid email address is required.");
        if (m.getGender() == null || m.getGender().trim().isEmpty())
            throw new LibraryException("Gender is required.");
    }

    // ── Transaction ─────────────────────────────────────────────────────────
    public static void validateTransaction(Transaction t) {
        if (t.getMemberId() <= 0)
            throw new LibraryException("A valid member must be selected.");
        if (t.getBookId() <= 0)
            throw new LibraryException("A valid book must be selected.");
        if (t.getDueDate() == null || t.getDueDate().isEmpty())
            throw new LibraryException("Due date is required.");
        if (t.getIssueDate() != null && !t.getIssueDate().isEmpty()
                && t.getDueDate().compareTo(t.getIssueDate()) <= 0)
            throw new LibraryException("Due date must be after issue date.");
    }
}