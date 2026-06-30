package com.library.repository;

import com.library.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AuthRepository {

    private final JdbcTemplate jdbc;
    public AuthRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public User findByUsername(String username) {
        List<User> users = jdbc.query(
            "SELECT * FROM users WHERE username=? AND is_active=1",
            (rs, row) -> {
                User u = new User();
                u.setUserId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("password"));
                u.setRole(rs.getString("role"));
                u.setActive(rs.getBoolean("is_active"));
                return u;
            }, username);
        return users.isEmpty() ? null : users.get(0);
    }
}