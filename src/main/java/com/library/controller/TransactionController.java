package com.library.controller;

import com.library.model.Transaction;
import com.library.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) { this.service = service; }

    @GetMapping("/all")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/active")
    public ResponseEntity<?> getActive() {
        return ResponseEntity.ok(service.getActive());
    }

    @PostMapping("/issue")
    public ResponseEntity<Map<String, String>> issue(@RequestBody Transaction t) {
        return ResponseEntity.ok(Map.of("message", service.issueBook(t)));
    }

    @PostMapping("/return/{txId}")
    public ResponseEntity<Map<String, String>> returnBook(
            @PathVariable int txId,
            @RequestParam(defaultValue = "1") int userId) {
        return ResponseEntity.ok(Map.of("message", service.returnBook(txId, userId)));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Integer>> stats() {
        return ResponseEntity.ok(Map.of(
            "active",  service.countActive(),
            "overdue", service.countOverdue()
        ));
    }
}