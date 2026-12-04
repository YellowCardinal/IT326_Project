package com.egg.repository;

import com.egg.model.Book;
import java.util.List;
import java.util.Optional;

/** Data access operations for book documents in the books collection. */
public interface BookRepository {

    Book save(Book book);

    Optional<Book> findById(String id);

    List<Book> findAll();

    Optional<BookReportDetails> findReportDetailsById(String id);

    void deleteById(String id);

    void deleteBySellerEmail(String email);

    record BookReportDetails(
            String title, String isbn, String author,
            Double price, String condition, String sellerEmail) { }
}
