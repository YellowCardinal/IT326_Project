package com.egg.repository;

import com.egg.model.Book;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static org.springframework.data.mongodb.core.query.Criteria.where;

/** MongoTemplate-backed implementation of BookRepository. */
@Repository
public class MongoBookRepository implements BookRepository {

    private final MongoTemplate mongoTemplate;

    public MongoBookRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Book save(Book book) {
        return mongoTemplate.save(book);
    }

    @Override
    public Optional<Book> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, Book.class));
    }

    @Override
    public List<Book> findAll() {
        return mongoTemplate.findAll(Book.class);
    }

    @Override
    public List<Book> findAvailableNotSoldBy(String sellerEmail) {
        Query query = new Query(
                where("isAvailable").ne(false)
                        .and("seller.email").ne(sellerEmail));
        return mongoTemplate.find(query, Book.class);
    }

    @Override
    public Optional<BookReportDetails> findReportDetailsById(String id) {
        MongoCollection<Document> books = mongoTemplate.getCollection("books");
        Document document = books.find(new Document("_id", id)).first();
        if (document == null && ObjectId.isValid(id)) {
            document = books.find(new Document("_id", new ObjectId(id))).first();
        }
        if (document == null) return Optional.empty();

        Document seller = document.get("seller", Document.class);
        Number price = document.get("price", Number.class);
        return Optional.of(new BookReportDetails(
                document.getString("title"),
                document.getString("isbn"),
                document.getString("author"),
                price == null ? null : price.doubleValue(),
                document.getString("condition"),
                seller == null ? null : seller.getString("email")));
    }

    @Override
    public void deleteById(String id) {
        mongoTemplate.remove(new Query(where("_id").is(id)), Book.class);
    }
}
