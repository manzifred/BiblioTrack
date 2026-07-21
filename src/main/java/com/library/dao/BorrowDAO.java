package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.BorrowRecord;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD operations for the borrow_records table.
 * Fine rate: $0.50 per day overdue.
 */
public class BorrowDAO {

    private static final double FINE_PER_DAY = 0.50;

    // ── Borrow ────────────────────────────────────────────────────────────────

    public boolean borrowBook(int bookId, String borrowerName, LocalDate dueDate) {
        String sql = "INSERT INTO borrow_records (book_id, borrower_name, borrow_date, due_date, status) " +
                     "VALUES (?, ?, CURRENT_DATE, ?, 'borrowed')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.setString(2, borrowerName);
            ps.setDate(3, Date.valueOf(dueDate));
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── Return ────────────────────────────────────────────────────────────────

    /**
     * Marks a record as returned and calculates fine if overdue.
     * Returns the fine amount (0 if on time).
     */
    public double returnBook(int recordId) {
        // 1. Fetch the record to calculate fine
        BorrowRecord rec = getById(recordId);
        if (rec == null) return -1;

        LocalDate today   = LocalDate.now();
        LocalDate dueDate = rec.getDueDate();
        double fine = 0;
        if (today.isAfter(dueDate)) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(dueDate, today);
            fine = days * FINE_PER_DAY;
        }

        // 2. Update the record
        String sql = "UPDATE borrow_records SET return_date = CURRENT_DATE, fine = ?, status = 'returned' WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, fine);
            ps.setInt(2, recordId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
        return fine;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    public List<BorrowRecord> getAllRecords() {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT br.*, b.title AS book_title " +
                     "FROM borrow_records br JOIN books b ON br.book_id = b.id " +
                     "ORDER BY br.borrow_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<BorrowRecord> getActiveBorrows() {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT br.*, b.title AS book_title " +
                     "FROM borrow_records br JOIN books b ON br.book_id = b.id " +
                     "WHERE br.status = 'borrowed' ORDER BY br.due_date";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public BorrowRecord getById(int id) {
        String sql = "SELECT br.*, b.title AS book_title " +
                     "FROM borrow_records br JOIN books b ON br.book_id = b.id WHERE br.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private BorrowRecord map(ResultSet rs) throws SQLException {
        BorrowRecord rec = new BorrowRecord();
        rec.setId(rs.getInt("id"));
        rec.setBookId(rs.getInt("book_id"));
        rec.setBookTitle(rs.getString("book_title"));
        rec.setBorrowerName(rs.getString("borrower_name"));
        rec.setBorrowDate(rs.getDate("borrow_date").toLocalDate());
        rec.setDueDate(rs.getDate("due_date").toLocalDate());
        Date ret = rs.getDate("return_date");
        if (ret != null) rec.setReturnDate(ret.toLocalDate());
        rec.setFine(rs.getDouble("fine"));
        rec.setStatus(rs.getString("status"));
        return rec;
    }
}
