package com.library.model;

import java.time.LocalDate;

/**
 * Represents one borrow / return transaction.
 */
public class BorrowRecord {

    private int       id;
    private int       bookId;
    private String    bookTitle;   // joined from books table
    private String    borrowerName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double    fine;
    private String    status;

    public BorrowRecord() {}

    // ── Getters ────────────────────────────────
    public int       getId()           { return id; }
    public int       getBookId()       { return bookId; }
    public String    getBookTitle()    { return bookTitle; }
    public String    getBorrowerName() { return borrowerName; }
    public LocalDate getBorrowDate()   { return borrowDate; }
    public LocalDate getDueDate()      { return dueDate; }
    public LocalDate getReturnDate()   { return returnDate; }
    public double    getFine()         { return fine; }
    public String    getStatus()       { return status; }

    // ── Setters ────────────────────────────────
    public void setId(int id)                         { this.id = id; }
    public void setBookId(int bookId)                 { this.bookId = bookId; }
    public void setBookTitle(String bookTitle)        { this.bookTitle = bookTitle; }
    public void setBorrowerName(String borrowerName)  { this.borrowerName = borrowerName; }
    public void setBorrowDate(LocalDate borrowDate)   { this.borrowDate = borrowDate; }
    public void setDueDate(LocalDate dueDate)         { this.dueDate = dueDate; }
    public void setReturnDate(LocalDate returnDate)   { this.returnDate = returnDate; }
    public void setFine(double fine)                  { this.fine = fine; }
    public void setStatus(String status)              { this.status = status; }
}
