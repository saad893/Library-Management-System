package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.repository.BookRepository;
import com.library.validator.Validators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);
    private final BookRepository repo;

    public BookService(BookRepository repo) { this.repo = repo; }

    public List<Book> getAllBooks() {
        log.info("Getting all books");
        return repo.findAll();
    }

    public Book getById(int id) {
        try {
            return repo.findById(id);
        } catch (Exception e) {
            log.error("Book not found id={}", id);
            throw new LibraryException("Book not found with id: " + id);
        }
    }

    public String addBook(Book b) {
        Validators.validateBook(b);
        try {
            repo.save(b);
            log.info("Book added: {}", b.getTitle());
            return "Book added successfully.";
        } catch (Exception e) {
            log.error("Error adding book: {}", e.getMessage());
            if (e.getMessage().contains("Duplicate"))
                throw new LibraryException("A book with this ISBN already exists.");
            throw new LibraryException("Error saving book: " + e.getMessage());
        }
    }

    public String updateBook(Book b) {
        Validators.validateBook(b);
        repo.update(b);
        log.info("Book updated id={}", b.getBookId());
        return "Book updated successfully.";
    }

    public String deleteBook(int id) {
        try {
            repo.deleteById(id);
            log.info("Book deleted id={}", id);
            return "Book deleted.";
        } catch (Exception e) {
            log.error("Cannot delete book id={}: {}", id, e.getMessage());
            throw new LibraryException("Cannot delete book — it may have active transactions.");
        }
    }

    public int count() { return repo.countAll(); }
}