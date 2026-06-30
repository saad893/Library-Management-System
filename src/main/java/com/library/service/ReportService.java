package com.library.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.library.model.Book;
import com.library.model.Fine;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final BookRepository bookRepo;
    private final MemberRepository memberRepo;
    private final TransactionRepository txRepo;
    private final JdbcTemplate jdbc;

    public ReportService(BookRepository bookRepo, MemberRepository memberRepo,
                         TransactionRepository txRepo, JdbcTemplate jdbc) {
        this.bookRepo   = bookRepo;
        this.memberRepo = memberRepo;
        this.txRepo     = txRepo;
        this.jdbc       = jdbc;
    }

    // ── Book Report PDF ──────────────────────────────────────────────────────
    public byte[] generateBookReport() throws Exception {
        log.info("Generating book report PDF");
        List<Book> books = bookRepo.findAll();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        Document doc = new Document(new PdfDocument(new PdfWriter(bos)));

        addTitle(doc, "Library Book Report");
        addSubtitle(doc, "Generated: " + LocalDate.now());

        Table table = new Table(UnitValue.createPercentArray(new float[]{3,2,2,1,1,1}));
        table.setWidth(UnitValue.createPercentValue(100));
        addHeaderRow(table, "Title", "ISBN", "Category", "Copies", "Available", "Rack");

        for (Book b : books) {
            table.addCell(cell(b.getTitle()));
            table.addCell(cell(b.getIsbn()));
            table.addCell(cell(b.getCategoryName() != null ? b.getCategoryName() : "-"));
            table.addCell(cell(String.valueOf(b.getTotalCopies())));
            table.addCell(cell(String.valueOf(b.getAvailable())));
            table.addCell(cell(b.getRackNo() != null ? b.getRackNo() : "-"));
        }

        doc.add(table);
        doc.add(new Paragraph("Total books: " + books.size()).setMarginTop(10));
        doc.close();
        return bos.toByteArray();
    }

    // ── Member Report PDF ────────────────────────────────────────────────────
    public byte[] generateMemberReport() throws Exception {
        log.info("Generating member report PDF");
        List<Member> members = memberRepo.findAll();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        Document doc = new Document(new PdfDocument(new PdfWriter(bos)));

        addTitle(doc, "Library Member Report");
        addSubtitle(doc, "Generated: " + LocalDate.now());

        Table table = new Table(UnitValue.createPercentArray(new float[]{3,3,1,1,2}));
        table.setWidth(UnitValue.createPercentValue(100));
        addHeaderRow(table, "Full Name", "Email", "Gender", "Status", "Joined");

        for (Member m : members) {
            table.addCell(cell(m.getFullName()));
            table.addCell(cell(m.getEmail()));
            table.addCell(cell(m.getGender()));
            table.addCell(cell(m.isActive() ? "Active" : "Inactive"));
            // joinedDate is a String in Member model
            table.addCell(cell(m.getJoinedDate() != null ? m.getJoinedDate().toString() : "-"));
        }

        doc.add(table);
        doc.add(new Paragraph("Total members: " + members.size()).setMarginTop(10));
        doc.close();
        return bos.toByteArray();
    }

    // ── Fine / Overdue Report PDF ────────────────────────────────────────────
    public byte[] generateFineReport(String from, String to) throws Exception {
        log.info("Generating fine report PDF from={} to={}", from, to);

        String sql = "SELECT f.fine_id, m.full_name, b.title, t.due_date, " +
                     "f.amount, f.paid, f.paid_date " +
                     "FROM fines f " +
                     "JOIN transactions t ON f.tx_id = t.tx_id " +
                     "JOIN members m ON t.member_id = m.member_id " +
                     "JOIN books   b ON t.book_id   = b.book_id " +
                     "WHERE t.due_date BETWEEN ? AND ? ORDER BY f.paid, t.due_date";

        List<Fine> fines = jdbc.query(sql, (rs, row) -> {
            Fine f = new Fine();
            f.setFineId(rs.getInt("fine_id"));
            f.setMemberName(rs.getString("full_name"));
            f.setBookTitle(rs.getString("title"));
            f.setDueDate(rs.getString("due_date"));          // String ✅
            f.setAmount(rs.getBigDecimal("amount"));         // BigDecimal ✅
            f.setPaid(rs.getBoolean("paid"));
            f.setPaidDate(rs.getString("paid_date"));        // String ✅
            return f;
        }, from, to);

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        Document doc = new Document(new PdfDocument(new PdfWriter(bos)));

        addTitle(doc, "Fine / Overdue Report");
        addSubtitle(doc, "Period: " + from + " to " + to);

        Table table = new Table(UnitValue.createPercentArray(new float[]{2,3,2,1,1}));
        table.setWidth(UnitValue.createPercentValue(100));
        addHeaderRow(table, "Member", "Book", "Due Date", "Fine (PKR)", "Paid");

        BigDecimal total = BigDecimal.ZERO;
        for (Fine f : fines) {
            table.addCell(cell(f.getMemberName()));
            table.addCell(cell(f.getBookTitle()));
            table.addCell(cell(f.getDueDate()));
            table.addCell(cell(f.getAmount() != null ? f.getAmount().toPlainString() : "0.00"));
            table.addCell(cell(f.isPaid() ? "Yes" : "No"));
            if (f.getAmount() != null) total = total.add(f.getAmount()); // BigDecimal ✅
        }

        doc.add(table);
        doc.add(new Paragraph("Total fines: PKR " + total.toPlainString() +
                              "  |  Records: " + fines.size()).setMarginTop(10));
        doc.close();
        return bos.toByteArray();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private void addTitle(Document doc, String text) {
        doc.add(new Paragraph(text)
                .setFontSize(18).setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(4));
    }

    private void addSubtitle(Document doc, String text) {
        doc.add(new Paragraph(text)
                .setFontSize(10)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(14));
    }

    private void addHeaderRow(Table table, String... headers) {
        for (String h : headers) {
            table.addHeaderCell(new Cell()
                    .add(new Paragraph(h).setBold())
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY));
        }
    }

    private Cell cell(String text) {
        return new Cell().add(new Paragraph(text != null ? text : ""));
    }
}