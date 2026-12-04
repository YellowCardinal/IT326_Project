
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
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public void setRefunded(Boolean refunded) {
        this.refunded = refunded;
    }
}
