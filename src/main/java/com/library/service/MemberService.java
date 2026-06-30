package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.Member;
import com.library.repository.MemberRepository;
import com.library.validator.Validators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private static final Logger log = LoggerFactory.getLogger(MemberService.class);
    private final MemberRepository repo;

    public MemberService(MemberRepository repo) { this.repo = repo; }

    public List<Member> getAllMembers() {
        log.info("Getting all members");
        return repo.findAll();
    }

    public Member getById(int id) {
        try {
            return repo.findById(id);
        } catch (Exception e) {
            throw new LibraryException("Member not found with id: " + id);
        }
    }

    public String addMember(Member m) {
        Validators.validateMember(m);
        try {
            repo.save(m);
            log.info("Member added: {}", m.getFullName());
            return "Member registered successfully.";
        } catch (Exception e) {
            log.error("Error adding member: {}", e.getMessage());
            if (e.getMessage().contains("Duplicate"))
                throw new LibraryException("A member with this email already exists.");
            throw new LibraryException("Error saving member: " + e.getMessage());
        }
    }

    public String updateMember(Member m) {
        Validators.validateMember(m);
        repo.update(m);
        log.info("Member updated id={}", m.getMemberId());
        return "Member updated successfully.";
    }

    public String deleteMember(int id) {
        try {
            repo.deleteById(id);
            log.info("Member deleted id={}", id);
            return "Member deleted.";
        } catch (Exception e) {
            log.error("Cannot delete member id={}: {}", id, e.getMessage());
            throw new LibraryException("Cannot delete member — they may have active transactions.");
        }
    }

    public int count() { return repo.countAll(); }
}