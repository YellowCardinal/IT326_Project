package com.egg.controller;

import com.egg.model.Book;
import com.egg.service.BookService;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookController {

    private BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books/search")
    public List<Book> searchBook(@RequestParam String title) {
        return bookService.findBooksByTitle(title);
    }

     @GetMapping("/api/books/for-sale")
    public ResponseEntity<?> booksForSale(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Student login required"));
        }
        String email = (String) session.getAttribute("loggedInAccountEmail");
        return ResponseEntity.ok(bookService.getBooksForSale(email));
    }

    @GetMapping("/api/books/{bookId}")
    public ResponseEntity<?> bookDetails(@PathVariable String bookId, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Student login required"));
        }
        return bookService.getBookDetails(bookId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("This book is not listed for sale")));
    }

    public record MessageResponse(String message) { }
}

