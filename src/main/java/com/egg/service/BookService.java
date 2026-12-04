
package com.egg.service;

import com.egg.model.Book;
import com.egg.repository.BookRepository;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.Locale;

import org.springframework.stereotype.Service;

@Service
public class BookService {

    private BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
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
                .sorted(Comparator.comparing(Book::getTitle,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .map(b -> new BookListing(b.getItemId(), b.getTitle(), b.getAuthor(),
                        b.getIsbn(), b.getPrice(), b.getCondition()))
                .toList();
    }

    public record BookListing(
            String bookId, String title, String author,
            String isbn, Double price, String condition) { 
                
            }
}
