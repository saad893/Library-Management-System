package com.library.repository;

import com.library.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TransactionRepository {

    private static final Logger log = LoggerFactory.getLogger(TransactionRepository.class);
    private final JdbcTemplate jdbc;

    public TransactionRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private final RowMapper<Transaction> rowMapper = (rs, rowNum) -> {
        Transaction t = new Transaction();
        t.setTxId(rs.getInt("tx_id"));
        t.setMemberId(rs.getInt("member_id"));
        t.setMemberName(rs.getString("member_name"));
        t.setBookId(rs.getInt("book_id"));
        t.setBookTitle(rs.getString("book_title"));
        t.setIssueDate(rs.getString("issue_date"));
        t.setDueDate(rs.getString("due_date"));
        t.setReturnDate(rs.getString("return_date"));
        t.setStatus(rs.getString("status"));
        t.setRemarks(rs.getString("remarks"));
        return t;
    };

    private static final String BASE_SQL =
        "SELECT t.*, m.full_name AS member_name, b.title AS book_title " +
        "FROM transactions t " +
        "JOIN members m ON t.member_id = m.member_id " +
        "JOIN books   b ON t.book_id   = b.book_id ";

    public List<Transaction> findAll() {
        log.debug("Fetching all transactions");
        return jdbc.query(BASE_SQL + "ORDER BY t.tx_id DESC", rowMapper);
    }

    public List<Transaction> findActive() {
        return jdbc.query(BASE_SQL + "WHERE t.status IN ('Issued','Overdue') ORDER BY t.due_date", rowMapper);
    }

    public int countActive() {
        return jdbc.queryForObject(
            "SELECT COUNT(*) FROM transactions WHERE status IN ('Issued','Overdue')", Integer.class);
    }

    public int countOverdue() {
        return jdbc.queryForObject(
            "SELECT COUNT(*) FROM transactions WHERE status IN ('Issued','Overdue') AND due_date < CURRENT_DATE",
            Integer.class);
    }

    /** Calls stored procedure sp_issue_book — fix: set vars separately */
    public String issueBook(int memberId, int bookId, int issuedBy, int days) {
        log.info("Issuing book_id={} to member_id={}", bookId, memberId);
        // Set output variables one at a time (jdbc.execute can't handle multi-statement)
        jdbc.execute("SET @txid = 0");
        jdbc.execute("SET @msg = ''");
        jdbc.update("CALL sp_issue_book(?,?,?,?,@txid,@msg)", memberId, bookId, issuedBy, days);
        String msg = jdbc.queryForObject("SELECT @msg", String.class);
        return msg != null ? msg : "Book issued successfully";
    }

    /** Calls stored procedure sp_return_book */
    public String returnBook(int txId, int userId) {
        log.info("Returning tx_id={}", txId);
        jdbc.execute("SET @fine = 0");
        jdbc.execute("SET @msg = ''");
        jdbc.update("CALL sp_return_book(?,?,@fine,@msg)", txId, userId);
        String msg = jdbc.queryForObject("SELECT @msg", String.class);
        return msg != null ? msg : "Book returned successfully";
    }
}