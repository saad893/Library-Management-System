package com.library.controller;

import com.library.service.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);
    private final ReportService service;

    public ReportController(ReportService service) { this.service = service; }

    @GetMapping("/books/pdf")
    public ResponseEntity<byte[]> booksPdf() throws Exception {
        log.info("Books PDF requested");
        byte[] pdf = service.generateBookReport();
        return pdfResponse(pdf, "books-report.pdf");
    }

    @GetMapping("/members/pdf")
    public ResponseEntity<byte[]> membersPdf() throws Exception {
        log.info("Members PDF requested");
        byte[] pdf = service.generateMemberReport();
        return pdfResponse(pdf, "members-report.pdf");
    }

    @GetMapping("/fines/pdf")
    public ResponseEntity<byte[]> finesPdf(
            @RequestParam(defaultValue = "2000-01-01") String from,
            @RequestParam(defaultValue = "2099-12-31") String to) throws Exception {
        log.info("Fines PDF requested from={} to={}", from, to);
        byte[] pdf = service.generateFineReport(from, to);
        return pdfResponse(pdf, "fines-report.pdf");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}