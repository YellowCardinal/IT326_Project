package com.egg.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.egg.model.Book;
import com.egg.model.ReportedBook;
import com.egg.model.Student;
import com.egg.repository.BookRepository;
import com.egg.repository.ReportedBookRepository;
import com.egg.repository.StudentRepository;

@Service
public class BookService {

    private BookRepository bookRepository;
    private ReportedBookRepository reportedBookRepository;
    private StudentRepository studentRepository;

    public BookService(
        BookRepository bookRepository,
        ReportedBookRepository reportedBookRepository,
        StudentRepository studentRepository) {

        this.bookRepository = bookRepository;
        this.reportedBookRepository = reportedBookRepository;
        this.studentRepository = studentRepository;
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


    public List<BookListing> findBooksByTitle(String title, String studentEmail) {
        if(title == null || title.isBlank()) {
                return getBooksForSale(studentEmail);
        }

        String keyword = title.trim().toLowerCase(Locale.ROOT);

        return getBooksForSale(studentEmail).stream()
                .filter(book -> book.title() != null
                        && book.title().toLowerCase(Locale.ROOT).contains(keyword))
                .toList();
    }

    public List<BookListing> findBooksByAuthor(String author, String studentEmail) {
        if(author == null || author.isBlank()) {
                return getBooksForSale((studentEmail));
        }

        String keyword = author.trim().toLowerCase(Locale.ROOT);

        return getBooksForSale(studentEmail).stream()
        .filter(book -> book.author() != null
                && book.author().toLowerCase(Locale.ROOT).contains(keyword))
        .toList();
    }
    
    public List<BookListing> findBooksByISBN(String isbn, String studentEmail) {
        if (isbn == null || isbn.isBlank()) {
            return getBooksForSale(studentEmail);
        }

        String keyword = isbn.replaceAll("[\\s-]", "");

        return getBooksForSale(studentEmail).stream()
                .filter(book -> book.isbn() != null
                        && book.isbn().replaceAll("[\\s-]", "").equalsIgnoreCase(keyword))
                .toList();
    }

        public boolean createBookListing(
                String email,
                String title,
                String author,
                String isbn,
                String condition,
                Double price,
                String description) {

        if (email == null || title == null || title.isBlank()
                || author == null || author.isBlank()
                || isbn == null || isbn.isBlank()
                || condition == null || price == null || price < 0) {
                return false;
        }

        Student seller = studentRepository.findByEmail(email)
                .orElse(null);

        if (seller == null) {
                return false;
        }

        Book book = new Book();
        book.setTitle(title.trim());
        book.setAuthor(author.trim());
        book.setIsbn(isbn.trim());
        book.setCondition(condition);
        book.setPrice(price);
        book.setDescription(description);
        book.setSeller(seller);
        book.setIsAvailable(true);

        bookRepository.save(book);

        return true;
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