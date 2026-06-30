package com.library.repository;

import com.library.model.Category;
import com.library.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CategoryRepository {

    private final JdbcTemplate jdbc;
    public CategoryRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<Category> findAll() {
        return jdbc.query("SELECT * FROM categories ORDER BY category_name",
            (rs, row) -> {
                Category c = new Category();
                c.setCategoryId(rs.getInt("category_id"));
                c.setCategoryName(rs.getString("category_name"));
                c.setDescription(rs.getString("description"));
                return c;
            });
    }
}