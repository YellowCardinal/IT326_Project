package com.egg.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.egg.operations.BookOperations;

@Document(collection = "books")
public class Book extends Item implements BookOperations {

    private String isbn;
    private String title;
    private String author;
    private String description;

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getDescription() { return description; }

    public String getBookDetails() {
        return "ISBN: " + isbn
                + ", Title: " + title
                + ", Author: " + author;
    }
}
