package com.egg.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.egg.service.BookService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class BookController {

    private BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books/search")
    public ResponseEntity<?> searchBook(
        @RequestParam String title,
        HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if(session == null || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Student login required"));
        }

        String email = (String) session.getAttribute("loggedInAccountEmail");

        return ResponseEntity.ok(bookService.findBooksByTitle(title, email));
         
   }

   @GetMapping("/books/search/author")
   public ResponseEntity<?> searchBookByAuthor(
        @RequestParam String author,
        HttpServletRequest request) {
        
        HttpSession session = request.getSession(false);

        if(session == null || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Student login required"));
        }

        String email = (String) session.getAttribute("loggedInAccountEmail");

        return ResponseEntity.ok(bookService.findBooksByAuthor(author, email));
   }
   
   @GetMapping("/books/search/isbn")
   public ResponseEntity<?> searchBookByISBN(
            @RequestParam String isbn,
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Student login required"));
        }

        String email = (String) session.getAttribute("loggedInAccountEmail");

        return ResponseEntity.ok(bookService.findBooksByISBN(isbn, email));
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

    @PostMapping("/api/books/{bookId}/report")
    public ResponseEntity<?> reportBook(
            @PathVariable String bookId,
            @RequestBody ReportBookRequest reportRequest,
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        // Verify that a student is logged in.
        if (session == null
                || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Student login required"));
        }

        // Validate the report reason.
        if (reportRequest.reason() == null
                || reportRequest.reason().isBlank()
                || reportRequest.reason().trim().length() > 500) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            "Please provide a reason (maximum 500 characters)"));
        }

        boolean reported = bookService.reportBook(
                bookId, reportRequest.reason());

        if (!reported) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(
                            "Book was not found or is no longer available"));
        }

        return ResponseEntity.ok(
                new MessageResponse("Book successfully reported"));
    }

    @PostMapping("/api/books")
    public ResponseEntity<?> createBook(
            @RequestBody CreateBookRequest bookRequest,
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Student login required"));
        }

        String email = (String) session.getAttribute("loggedInAccountEmail");

        boolean created = bookService.createBookListing(
                email,
                bookRequest.title(),
                bookRequest.author(),
                bookRequest.isbn(),
                bookRequest.condition(),
                bookRequest.price(),
                bookRequest.description());

        if (!created) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Failed to create book listing"));
        }

        return ResponseEntity.ok(
                new MessageResponse("Book listed successfully"));
    }

    public record CreateBookRequest(
            String title,
            String author,
            String isbn,
            String condition,
            Double price,
            String description) { }

    public record ReportBookRequest(String reason) { }

    public record MessageResponse(String message) { }
}

