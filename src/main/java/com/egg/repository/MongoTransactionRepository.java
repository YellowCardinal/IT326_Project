
package com.egg.repository;

import com.egg.model.Book;
import com.egg.model.Meeting;
import com.egg.model.Transaction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Repository
public class MongoTransactionRepository extends TransactionRepository {

    private final MongoTemplate mongoTemplate;

    public MongoTransactionRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Transaction save(Transaction transaction) {
        return mongoTemplate.save(transaction);
    }

    @Override
    public Optional<Transaction> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, Transaction.class));
    }

    @Override
    public List<Transaction> findAll() {
        return mongoTemplate.findAll(Transaction.class);
    }

    @Override
    public void deleteById(String id) {
        mongoTemplate.remove(new Query(where("_id").is(id)), Transaction.class);
    }

    // new methods for view-transaction page
    @Override
    public List<Transaction> findByBuyerId(String buyerId) {
        return mongoTemplate.find(Query.query(where("buyerId").is(buyerId)), Transaction.class);
    }

    @Override
    public Optional<String> findBookTitle(String bookId) {
        if (bookId == null) return Optional.empty();
        return Optional.ofNullable(mongoTemplate.findById(bookId, Book.class))
                .map(Book::getTitle);
    }

    @Override
    public Optional<Meeting> findMeetingByTransactionId(String transactionId) {
        return mongoTemplate.query(Meeting.class)
                .matching(Query.query(where("transactionId").is(transactionId)))
                .first();
    }

    // Updates only the transactions collection. Disputes reference the transaction by id, so there are no copies to sync.
    public boolean updateTransactionStatus(String transactionId, String status) {
        if (transactionId == null || transactionId.isBlank()) return false;

        Object mongoId = ObjectId.isValid(transactionId)
                ? new ObjectId(transactionId) : transactionId;
        UpdateResult result = mongoTemplate.updateFirst(
                Query.query(where("_id").is(mongoId)),
                new Update().set("transactionStatus", status),
                Transaction.class);
        return result.getMatchedCount() > 0;
    }

    @Override
    public boolean refundPendingTransaction(String transactionId, String buyerId) {
        if (transactionId == null || transactionId.isBlank()
                || buyerId == null || buyerId.isBlank()) {
            return false;
        }

        Object mongoId = ObjectId.isValid(transactionId)
                ? new ObjectId(transactionId) : transactionId;

        Query query = Query.query(
                where("_id").is(mongoId)
                        .and("buyerId").is(buyerId)
                        .and("transactionStatus").is("Pending")
                        .and("refunded").ne(true)
        );

        Update update = new Update()
                .set("refunded", true)
                .set("transactionStatus", "Refunded")
                .set("paymentStatus", "Refunded");

        UpdateResult result = mongoTemplate.updateFirst(
                query, update, Transaction.class);

        return result.getMatchedCount() > 0;
    }

    @Override
    public Optional<Transaction> findPendingByBookIdAndSellerId(
            String bookId, String sellerId) {

        Query query = Query.query(
                where("bookId").is(bookId)
                        .and("sellerId").is(sellerId)
                        .and("transactionStatus").is("Pending")
        );

        return Optional.ofNullable(
                mongoTemplate.findOne(query, Transaction.class));
    }

    @Override
    public boolean cancelPendingTransaction(
            String transactionId, String sellerId) {

        if (transactionId == null || transactionId.isBlank()
                || sellerId == null || sellerId.isBlank()) {
            return false;
        }

        Object mongoId = ObjectId.isValid(transactionId)
                ? new ObjectId(transactionId) : transactionId;

        Query query = Query.query(
                where("_id").is(mongoId)
                        .and("sellerId").is(sellerId)
                        .and("transactionStatus").is("Pending")
                        .and("refunded").ne(true)
        );

        Update update = new Update()
                .set("transactionStatus", "Cancelled")
                .set("paymentStatus", "Refunded")
                .set("refunded", true);

        return mongoTemplate.updateFirst(
                query, update, Transaction.class
        ).getMatchedCount() > 0;
    }
}
