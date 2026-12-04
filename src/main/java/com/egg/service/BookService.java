package com.egg.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.egg.model.Book;
import com.egg.model.ReportedBook;
import com.egg.repository.BookRepository;
import com.egg.repository.ReportedBookRepository;

@Service
public class BookService {

    private BookRepository bookRepository;
    private ReportedBookRepository reportedBookRepository;

    public BookService(
        BookRepository bookRepository,
        ReportedBookRepository reportedBookRepository) {
                this.bookRepository = bookRepository;
                this.reportedBookRepository = reportedBookRepository;
        }


    public boolean reportBook(String bookId, String reason) {

        if (bookId == null || bookId.isBlank()
                || reason == null || reason.isBlank()) {
                return false;
        }

        // Make sure the book exists and is still available.
        var book = bookRepository.findBookDataById(bookId);

        if (book.isEmpty()
                || Boolean.FALSE.equals(book.get().isAvailable())) {
                return false;
        }

        // Create and save the report.
        ReportedBook report = new ReportedBook();
        report.setBookId(bookId);
        report.setReason(reason.trim());

        reportedBookRepository.save(report);

        return true;
        }


    public List<Book> findBooksByTitle(String title) {
        return bookRepository.findAll().stream()
                .filter(book -> book.getTitle() != null
                        && book.getTitle().toLowerCase()
                                .contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<BookListing> getBooksForSale(String studentEmail) {
        if (studentEmail == null) return List.of();
        String email = studentEmail.trim().toLowerCase(Locale.ROOT);
        return bookRepository.findAvailableNotSoldBy(email).stream()
                .sorted(Comparator.comparing(BookRepository.BookData::title,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .map(b -> new BookListing(b.id(), b.title(), b.author(),
                        b.isbn(), b.price(), b.condition()))
                .toList();
    }

    public Optional<BookDetails> getBookDetails(String bookId) {
        if (bookId == null || bookId.isBlank()) return Optional.empty();
        return bookRepository.findBookDataById(bookId)
                .filter(b -> !Boolean.FALSE.equals(b.isAvailable()))
                .map(b -> new BookDetails(
                        b.id(), b.title(), b.author(), b.isbn(),
                        b.price(), b.condition(), b.description(),
                        b.sellerFirstName()));
    }

    public record BookListing(
            String bookId, String title, String author,
            String isbn, Double price, String condition) { }

    public record BookDetails(
            String bookId, String title, String author, String isbn,
            Double price, String condition, String description,
            String sellerFirstName) { }
}