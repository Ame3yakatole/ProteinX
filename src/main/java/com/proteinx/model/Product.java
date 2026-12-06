package com.proteinx.model;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String subtitle;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private String badge;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private String kind;

    public Product() {}

    public Product(String id, String title, String subtitle, int price, int stock, String badge, boolean active, String kind) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.price = price;
        this.stock = stock;
        this.badge = badge;
        this.active = active;
        this.kind = kind;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
}
