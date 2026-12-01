
package com.egg.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "transactions")
public class Transaction {

    @Id
    private String transactionId;
    private String buyerId;
    private String sellerId;
    private String bookId;
    private Double amount;
    private String paymentStatus;
    private String transactionStatus;
    private Boolean refunded;

    public String getTransactionId() { return transactionId; }
    public String getBuyerId() { return buyerId; }
    public String getSellerId() { return sellerId; }
    public String getBookId() { return bookId; }
    public Double getAmount() { return amount; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getTransactionStatus() { return transactionStatus; }
    public Boolean getRefunded() { return refunded; }
}
