package com.library.controller;

import com.library.model.DashboardStats;
import com.library.service.BookService;
import com.library.service.MemberService;
import com.library.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final BookService bookService;
    private final MemberService memberService;
    private final TransactionService txService;

    public DashboardController(BookService bookService, MemberService memberService,
                               TransactionService txService) {
        this.bookService   = bookService;
        this.memberService = memberService;
        this.txService     = txService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> stats() {
        DashboardStats s = new DashboardStats();
        s.setTotalBooks(bookService.count());
        s.setTotalMembers(memberService.count());
        s.setActiveIssues(txService.countActive());
        s.setOverdueCount(txService.countOverdue());
        return ResponseEntity.ok(s);
    }
}