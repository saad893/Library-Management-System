package com.library.model;

import java.math.BigDecimal;

public class Fine {

    private int fineId;
    private int txId;
    private BigDecimal amount;
    private boolean paid;

    // String fields for JDBC compatibility with ReportService
    private String paidDate;
    private String dueDate;

    // Joined display fields
    private String memberName;
    private String bookTitle;

    public Fine() {}

    // Getters & Setters
    public int getFineId() { return fineId; }
    public void setFineId(int fineId) { this.fineId = fineId; }

    public int getTxId() { return txId; }
    public void setTxId(int txId) { this.txId = txId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public String getPaidDate() { return paidDate; }
    public void setPaidDate(String paidDate) { this.paidDate = paidDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
}