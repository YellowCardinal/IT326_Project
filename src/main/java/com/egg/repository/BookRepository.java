package com.egg.repository;

import com.egg.model.Book;
import java.util.List;
import java.util.Optional;

/** Data access operations for book documents in the books collection. */
public abstract class BookRepository {

    public abstract Book save(Book book);

    public abstract Optional<Book> findById(String id);

    public abstract boolean markAsSoldIfAvailable(String id);

    // Makes a previously sold book available again.
    public abstract boolean markAsAvailable(String id);
    
    public abstract List<Book> findAll();

    public abstract List<BookData> findAvailableNotSoldBy(String sellerEmail);

    // Finds all book listings belonging to a seller.
    public abstract List<BookData> findBySellerEmail(String sellerEmail);

    // Makes a book unavailable, even if it is already unavailable.
    public abstract boolean markUnavailable(String id);

    public abstract Optional<BookData> findBookDataById(String id);

    public abstract Optional<BookReportDetails> findReportDetailsById(String id);

    public abstract void deleteById(String id);

    public abstract void deleteBySellerEmail(String email);

    public record BookReportDetails(
            String title, String isbn, String author,
            Double price, String condition, String sellerEmail) { }

    public record BookData(
            String id, String title, String author, String isbn,
            Double price, String condition, String description,
            Boolean isAvailable, String sellerEmail, String sellerFirstName) { }
}
