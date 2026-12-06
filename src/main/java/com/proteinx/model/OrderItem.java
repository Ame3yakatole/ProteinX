package com.proteinx.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class OrderItem {
    private String productId;
    private String title;
    private int unitPrice;
    private int quantity;

    public OrderItem() {}

    public OrderItem(String productId, String title, int unitPrice, int quantity) {
        this.productId = productId;
        this.title = title;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getUnitPrice() { return unitPrice; }
    public void setUnitPrice(int unitPrice) { this.unitPrice = unitPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
