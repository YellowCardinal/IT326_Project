
package com.egg.repository;

import com.egg.model.Meeting;
import com.egg.model.Transaction;
import java.util.List;
import java.util.Optional;

public abstract class TransactionRepository {

    public abstract Transaction save(Transaction transaction);

    public abstract Optional<Transaction> findById(String id);

    public abstract List<Transaction> findAll();

    public abstract void deleteById(String id);

    // this is for student view page

    public abstract List<Transaction> findByBuyerId(String buyerId);

    public abstract Optional<String> findBookTitle(String bookId);

    public abstract Optional<Meeting> findMeetingByTransactionId(String transactionId);

    public abstract boolean updateTransactionStatus(String transactionId, String status);

    // Refunds a pending transaction belonging to the specified buyer.
    public abstract boolean refundPendingTransaction(String transactionId, String buyerId);

    // Finds a pending sale for a specific book and seller.
    public abstract Optional<Transaction> findPendingByBookIdAndSellerId(
            String bookId, String sellerId);

    // Cancels a pending sale and records the simulated refund.
    public abstract boolean cancelPendingTransaction(String transactionId, String sellerId);
}
