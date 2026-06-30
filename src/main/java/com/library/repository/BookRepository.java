package com.library.repository;

import com.library.model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BookRepository {

    private static final Logger log = LoggerFactory.getLogger(BookRepository.class);
    private final JdbcTemplate jdbc;

    public BookRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private final RowMapper<Book> rowMapper = (rs, rowNum) -> {
        Book b = new Book();
        b.setBookId(rs.getInt("book_id"));
        b.setTitle(rs.getString("title"));
        b.setIsbn(rs.getString("isbn"));
        b.setCategoryId(rs.getObject("category_id") != null ? rs.getInt("category_id") : null);
        b.setCategoryName(rs.getString("category_name"));
        b.setEdition(rs.getString("edition"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailable(rs.getInt("available"));
        b.setRackNo(rs.getString("rack_no"));
        b.setDescription(rs.getString("description"));
        return b;
    };

    public List<Book> findAll() {
        String sql = "SELECT b.*, c.category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id ORDER BY b.title";
        log.debug("Fetching all books");
        return jdbc.query(sql, rowMapper);
    }

    public Book findById(int id) {
        String sql = "SELECT b.*, c.category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id WHERE b.book_id = ?";
        return jdbc.queryForObject(sql, rowMapper, id);
    }

    public void save(Book b) {
        String sql = "INSERT INTO books(title, isbn, category_id, edition, pub_year, total_copies, available, rack_no, description) " +
                     "VALUES (?,?,?,?,?,?,?,?,?)";
        log.debug("Saving book: {}", b.getTitle());
        jdbc.update(sql, b.getTitle(), b.getIsbn(), b.getCategoryId(), b.getEdition(),
                    b.getPubYear(), b.getTotalCopies(), b.getTotalCopies(),
                    b.getRackNo(), b.getDescription());
    }

    public void update(Book b) {
        String sql = "UPDATE books SET title=?, isbn=?, category_id=?, edition=?, pub_year=?, " +
                     "total_copies=?, rack_no=?, description=? WHERE book_id=?";
        log.debug("Updating book id={}", b.getBookId());
        jdbc.update(sql, b.getTitle(), b.getIsbn(), b.getCategoryId(), b.getEdition(),
                    b.getPubYear(), b.getTotalCopies(), b.getRackNo(), b.getDescription(), b.getBookId());
    }

    public void deleteById(int id) {
        log.debug("Deleting book id={}", id);
        jdbc.update("DELETE FROM books WHERE book_id=?", id);
    }

    public int countAll() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM books", Integer.class);
    }
}