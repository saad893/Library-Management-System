package com.library.repository;

import com.library.model.Member;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MemberRepository {

    private static final Logger log = LoggerFactory.getLogger(MemberRepository.class);
    private final JdbcTemplate jdbc;

    public MemberRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private final RowMapper<Member> rowMapper = (rs, rowNum) -> {
        Member m = new Member();
        m.setMemberId(rs.getInt("member_id"));
        m.setFullName(rs.getString("full_name"));
        m.setEmail(rs.getString("email"));
        m.setPhone(rs.getString("phone"));
        m.setDob(rs.getString("dob"));
        m.setGender(rs.getString("gender"));
        m.setAddress(rs.getString("address"));
        m.setActive(rs.getBoolean("is_active"));
        m.setJoinedDate(rs.getString("joined_date"));
        return m;
    };

    public List<Member> findAll() {
        log.debug("Fetching all members");
        return jdbc.query("SELECT * FROM members ORDER BY full_name", rowMapper);
    }

    public Member findById(int id) {
        return jdbc.queryForObject("SELECT * FROM members WHERE member_id=?", rowMapper, id);
    }

    public void save(Member m) {
        String sql = "INSERT INTO members(full_name, email, phone, dob, gender, address, is_active, joined_date) " +
                     "VALUES (?,?,?,?,?,?,?,CURRENT_DATE)";
        log.debug("Saving member: {}", m.getFullName());
        jdbc.update(sql, m.getFullName(), m.getEmail(), m.getPhone(),
                    m.getDob(), m.getGender(), m.getAddress(), m.isActive());
    }

    public void update(Member m) {
        String sql = "UPDATE members SET full_name=?, email=?, phone=?, dob=?, gender=?, address=?, is_active=? " +
                     "WHERE member_id=?";
        log.debug("Updating member id={}", m.getMemberId());
        jdbc.update(sql, m.getFullName(), m.getEmail(), m.getPhone(),
                    m.getDob(), m.getGender(), m.getAddress(), m.isActive(), m.getMemberId());
    }

    public void deleteById(int id) {
        log.debug("Deleting member id={}", id);
        jdbc.update("DELETE FROM members WHERE member_id=?", id);
    }

    public int countAll() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM members", Integer.class);
    }
}