package com.egg.repository;

import com.egg.model.Dispute;
import com.egg.model.Transaction;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

/** Keeps the transaction document and embedded dispute transaction copies aligned. */
@Component
public class TransactionDisputeSynchronizer {
    private final MongoTemplate mongoTemplate;

    public TransactionDisputeSynchronizer(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Transaction saveTransaction(Transaction transaction) {
        Transaction saved = mongoTemplate.save(transaction);
        synchronizeDisputes(saved);
        return saved;
    }

    public Dispute saveDispute(Dispute dispute) {
        Transaction transaction = dispute.getTransaction();
        if (transaction != null) {
            transaction = mongoTemplate.save(transaction);
        }

        Dispute saved = mongoTemplate.save(dispute);
        if (transaction != null) {
            synchronizeDisputes(transaction);
        }
        return saved;
    }

    private void synchronizeDisputes(Transaction transaction) {
        if (transaction == null || transaction.getTransactionId() == null) return;

        Document transactionDocument = new Document();
        mongoTemplate.getConverter().write(transaction, transactionDocument);
        mongoTemplate.getCollection("disputes").updateMany(
                transactionIdFilter("transaction._id", "transaction.transactionId",
                        transaction.getTransactionId()),
                Updates.set("transaction", transactionDocument));
    }

    public boolean updateTransactionStatus(String transactionId, String status) {
        if (transactionId == null || transactionId.isBlank()) return false;

        UpdateResult result = mongoTemplate.getCollection("transactions").updateOne(
                idFilter(transactionId), Updates.set("transactionStatus", status));
        mongoTemplate.getCollection("disputes").updateMany(
                transactionIdFilter("transaction._id", "transaction.transactionId", transactionId),
                Updates.set("transaction.transactionStatus", status));
        return result.getMatchedCount() > 0;
    }

    private Bson transactionIdFilter(String objectIdPath, String stringIdPath, String id) {
        return Filters.or(idFilter(objectIdPath, id), Filters.eq(stringIdPath, id));
    }

    private Bson idFilter(String id) {
        return idFilter("_id", id);
    }

    private Bson idFilter(String path, String id) {
        if (ObjectId.isValid(id)) {
            return Filters.in(path, new ObjectId(id), id);
        }
        return Filters.eq(path, id);
    }
}
