package com.egg.repository;

import com.egg.model.Book;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.core.query.Update;
import java.util.ArrayList;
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
    public boolean markAsSoldIfAvailable(String id) {
        Query query = new Query(
                where("_id").is(id)
                        .and("isAvailable").ne(false)
        );

        long modifiedCount = mongoTemplate.updateFirst(
                query,
                new Update().set("isAvailable", false),
                Book.class
        ).getModifiedCount();

        if (modifiedCount == 0 && ObjectId.isValid(id)) {
            query = new Query(
                    where("_id").is(new ObjectId(id))
                            .and("isAvailable").ne(false)
            );

            modifiedCount = mongoTemplate.updateFirst(
                    query,
                    new Update().set("isAvailable", false),
                    Book.class
            ).getModifiedCount();
        }

        return modifiedCount > 0;
    }

    @Override
    public boolean markUnavailable(String id) {
        if (id == null || id.isBlank()) return false;

        Query query = new Query(where("_id").is(id));

        long matchedCount = mongoTemplate.updateFirst(
                query,
                new Update().set("isAvailable", false),
                Book.class
        ).getMatchedCount();

        if (matchedCount == 0 && ObjectId.isValid(id)) {
            query = new Query(where("_id").is(new ObjectId(id)));

            matchedCount = mongoTemplate.updateFirst(
                    query,
                    new Update().set("isAvailable", false),
                    Book.class
            ).getMatchedCount();
        }

        return matchedCount > 0;
    }

    @Override
    public boolean markAsAvailable(String id) {
        if (id == null || id.isBlank()) return false;

        Query query = new Query(where("_id").is(id));

        long matchedCount = mongoTemplate.updateFirst(
                query,
                new Update().set("isAvailable", true),
                Book.class
        ).getMatchedCount();

        // Try ObjectId format if the ID is stored as an ObjectId.
        if (matchedCount == 0 && ObjectId.isValid(id)) {
            query = new Query(where("_id").is(new ObjectId(id)));

            matchedCount = mongoTemplate.updateFirst(
                    query,
                    new Update().set("isAvailable", true),
                    Book.class
            ).getMatchedCount();
        }

        return matchedCount > 0;
    }

    @Override
    public List<Book> findAll() {
        return mongoTemplate.findAll(Book.class);
    }

    @Override
    public List<BookData> findAvailableNotSoldBy(String sellerEmail) {
        Document filter = new Document("isAvailable", new Document("$ne", false))
                .append("seller.email", new Document("$ne", sellerEmail));
        List<BookData> result = new ArrayList<>();
        for (Document d : mongoTemplate.getCollection("books").find(filter)) {
            result.add(toBookData(d));
        }
        return result;
    }

    @Override
    public List<BookData> findBySellerEmail(String sellerEmail) {
        if (sellerEmail == null || sellerEmail.isBlank()) {
            return List.of();
        }

        Document filter = new Document("seller.email", sellerEmail);

        List<BookData> result = new ArrayList<>();

        for (Document d : mongoTemplate.getCollection("books").find(filter)) {
            result.add(toBookData(d));
        }

        return result;
    }

    @Override
    public Optional<BookData> findBookDataById(String id) {
        if (id == null) return Optional.empty();
        MongoCollection<Document> books = mongoTemplate.getCollection("books");
        Document document = books.find(new Document("_id", id)).first();
        if (document == null && ObjectId.isValid(id)) {
            document = books.find(new Document("_id", new ObjectId(id))).first();
        }
        return Optional.ofNullable(document).map(this::toBookData);
    }

    private BookData toBookData(Document d) {
        Object id = d.get("_id");
        Number price = d.get("price") instanceof Number n ? n : null;
        Boolean available = d.get("isAvailable") instanceof Boolean b ? b : null;
        Document seller = d.get("seller") instanceof Document s ? s : null;
        return new BookData(
                id == null ? null : id.toString(),
                d.getString("title"),
                d.getString("author"),
                d.getString("isbn"),
                price == null ? null : price.doubleValue(),
                d.getString("condition"),
                d.getString("description"),
                available,
                seller == null ? null : seller.getString("email"),
                seller == null ? null : seller.getString("firstName"));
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

    @Override
    public void deleteBySellerEmail(String email) {
        mongoTemplate.remove(
            new Query(where("seller.email").is(email)),
            Book.class
        );
    }
}