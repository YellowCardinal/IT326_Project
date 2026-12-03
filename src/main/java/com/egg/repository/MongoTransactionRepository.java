
package com.egg.repository;

import com.egg.model.Book;
import com.egg.model.Meeting;
import com.egg.model.Transaction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Repository
public class MongoTransactionRepository implements TransactionRepository {

    private final MongoTemplate mongoTemplate;
    private final TransactionDisputeSynchronizer synchronizer;

    public MongoTransactionRepository(
            MongoTemplate mongoTemplate, TransactionDisputeSynchronizer synchronizer) {
        this.mongoTemplate = mongoTemplate;
        this.synchronizer = synchronizer;
    }

    @Override
    public Transaction save(Transaction transaction) {
        return synchronizer.saveTransaction(transaction);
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

    // Goes through the synchronizer so the copies embedded in disputes stay in sync
    @Override
    public boolean updateTransactionStatus(String transactionId, String status) {
        return synchronizer.updateTransactionStatus(transactionId, status);
    }
}
