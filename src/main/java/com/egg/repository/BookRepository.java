package com.egg.repository;

import com.egg.model.Book;
import java.util.List;
import java.util.Optional;

/** Data access operations for book documents in the books collection. */
public interface BookRepository {

    Book save(Book book);

    Optional<Book> findById(String id);

    boolean markAsSoldIfAvailable(String id);

    // Makes a previously sold book available again.
    boolean markAsAvailable(String id);
    
    List<Book> findAll();

    List<BookData> findAvailableNotSoldBy(String sellerEmail);

    // Finds all book listings belonging to a seller.
    List<BookData> findBySellerEmail(String sellerEmail);

    // Makes a book unavailable, even if it is already unavailable.
    boolean markUnavailable(String id);

    Optional<BookData> findBookDataById(String id);

    Optional<BookReportDetails> findReportDetailsById(String id);

    void deleteById(String id);

    void deleteBySellerEmail(String email);

    record BookReportDetails(
            String title, String isbn, String author,
            Double price, String condition, String sellerEmail) { }

    record BookData(
            String id, String title, String author, String isbn,
            Double price, String condition, String description,
            Boolean isAvailable, String sellerEmail, String sellerFirstName) { }
}