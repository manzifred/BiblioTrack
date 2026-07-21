package com.library.model;

/**
 * Plain data class representing a book row.
 */
public class Book {

    private int    id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private int    totalCopies;
    private int    available;

    public Book() {}

    public Book(int id, String title, String author, String isbn,
                String category, int totalCopies, int available) {
        this.id          = id;
        this.title       = title;
        this.author      = author;
        this.isbn        = isbn;
        this.category    = category;
        this.totalCopies = totalCopies;
        this.available   = available;
    }

    // ── Getters ────────────────────────────────
    public int    getId()          { return id; }
    public String getTitle()       { return title; }
    public String getAuthor()      { return author; }
    public String getIsbn()        { return isbn; }
    public String getCategory()    { return category; }
    public int    getTotalCopies() { return totalCopies; }
    public int    getAvailable()   { return available; }

    // ── Setters ────────────────────────────────
    public void setId(int id)                   { this.id = id; }
    public void setTitle(String title)          { this.title = title; }
    public void setAuthor(String author)        { this.author = author; }
    public void setIsbn(String isbn)            { this.isbn = isbn; }
    public void setCategory(String category)   { this.category = category; }
    public void setTotalCopies(int totalCopies){ this.totalCopies = totalCopies; }
    public void setAvailable(int available)    { this.available = available; }

    /** Human-readable availability label shown in the table. */
    public String getStatus() {
        return available > 0 ? "Available (" + available + ")" : "Not Available";
    }

    @Override
    public String toString() {
        return title + " – " + author;
    }
}
