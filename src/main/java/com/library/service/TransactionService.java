package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.Transaction;
import com.library.repository.TransactionRepository;
import com.library.validator.Validators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository repo;

    public TransactionService(TransactionRepository repo) { this.repo = repo; }

    public List<Transaction> getAll()    { return repo.findAll(); }
    public List<Transaction> getActive() { return repo.findActive(); }
    public int countActive()   { return repo.countActive(); }
    public int countOverdue()  { return repo.countOverdue(); }

    public String issueBook(Transaction t) {
        Validators.validateTransaction(t);
        try {
            // default loan = 14 days
            String msg = repo.issueBook(t.getMemberId(), t.getBookId(),
                                        t.getIssuedBy() != null ? t.getIssuedBy() : 1, 14);
            if (msg.startsWith("Error"))
                throw new LibraryException(msg);
            log.info("Book issued: member={} book={}", t.getMemberId(), t.getBookId());
            return msg;
        } catch (LibraryException le) {
            throw le;
        } catch (Exception e) {
            log.error("Issue book error: {}", e.getMessage());
            throw new LibraryException("Could not issue book: " + e.getMessage());
        }
    }

    public String returnBook(int txId, int userId) {
        try {
            String msg = repo.returnBook(txId, userId);
            if (msg.startsWith("Error"))
                throw new LibraryException(msg);
            log.info("Book returned: tx={}", txId);
            return msg;
        } catch (LibraryException le) {
            throw le;
        } catch (Exception e) {
            log.error("Return book error: {}", e.getMessage());
            throw new LibraryException("Could not return book: " + e.getMessage());
        }
    }
}