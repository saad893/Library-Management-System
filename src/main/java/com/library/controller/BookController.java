package com.library.controller;

import com.library.model.Book;
import com.library.model.Category;
import com.library.repository.CategoryRepository;
import com.library.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookService service;
    private final CategoryRepository catRepo;

    public BookController(BookService service, CategoryRepository catRepo) {
        this.service = service;
        this.catRepo  = catRepo;
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllBooks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable int id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> add(@RequestBody Book b) {
        return ResponseEntity.ok(Map.of("message", service.addBook(b)));
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, String>> update(@RequestBody Book b) {
        return ResponseEntity.ok(Map.of("message", service.updateBook(b)));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable int id) {
        return ResponseEntity.ok(Map.of("message", service.deleteBook(id)));
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Integer>> count() {
        return ResponseEntity.ok(Map.of("count", service.count()));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> categories() {
        return ResponseEntity.ok(catRepo.findAll());
    }
}