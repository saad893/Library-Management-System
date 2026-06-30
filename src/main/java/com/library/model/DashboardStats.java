package com.library.model;

public class DashboardStats {
    private int totalBooks;
    private int totalMembers;
    private int activeIssues;
    private int overdueCount;
    private double totalFines;

    public int getTotalBooks() { return totalBooks; }
    public void setTotalBooks(int totalBooks) { this.totalBooks = totalBooks; }

    public int getTotalMembers() { return totalMembers; }
    public void setTotalMembers(int totalMembers) { this.totalMembers = totalMembers; }

    public int getActiveIssues() { return activeIssues; }
    public void setActiveIssues(int activeIssues) { this.activeIssues = activeIssues; }

    public int getOverdueCount() { return overdueCount; }
    public void setOverdueCount(int overdueCount) { this.overdueCount = overdueCount; }

    public double getTotalFines() { return totalFines; }
    public void setTotalFines(double totalFines) { this.totalFines = totalFines; }
}