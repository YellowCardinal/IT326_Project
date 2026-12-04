package com.egg.model;

import org.springframework.data.annotation.Id;

public class Item {

    @Id
    private String itemId;

    private Double price;
    private String condition;
    private Student seller;
    private Boolean isAvailable;

    public String getItemId() { return itemId; }
    public Double getPrice() { return price; }
    public String getCondition() { return condition; }
    public Student getSeller() { return seller; }
    public Boolean getIsAvailable() { return isAvailable; }

    public void updatePrice(Double newPrice) {
        this.price = newPrice;
    }

    public void markAsSold() {
        this.isAvailable = false;
    }
}
