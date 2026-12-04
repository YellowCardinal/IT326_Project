
package com.egg.repository;

import com.egg.model.Meeting;
import com.egg.model.Transaction;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(String id);

    List<Transaction> findAll();

    void deleteById(String id);

    // this is for student view page

    List<Transaction> findByBuyerId(String buyerId);

    Optional<String> findBookTitle(String bookId);

    Optional<Meeting> findMeetingByTransactionId(String transactionId);

    boolean updateTransactionStatus(String transactionId, String status);

    // Refunds a pending transaction belonging to the specified buyer.
    boolean refundPendingTransaction(String transactionId, String buyerId);

    // Finds a pending sale for a specific book and seller.
    Optional<Transaction> findPendingByBookIdAndSellerId(
            String bookId, String sellerId);

    // Cancels a pending sale and records the simulated refund.
    boolean cancelPendingTransaction(String transactionId, String sellerId);
}
