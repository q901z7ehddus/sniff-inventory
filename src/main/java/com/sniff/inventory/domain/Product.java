package com.sniff.inventory.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String category;
    private int currentQuantity;
    private int minStock;
    private int price;
    private String unit;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Builder
    public Product(String name, String category, int currentQuantity, int minStock, int price, String unit) {
        this.name = name;
        this.category = category;
        this.currentQuantity = currentQuantity;
        this.minStock = minStock;
        this.price = price;
        this.unit = unit != null ? unit : "개";
    }

    public void addStock(int quantity) {
        this.currentQuantity += quantity;
    }

    public void removeStock(int quantity) {
        if (this.currentQuantity < quantity) {
            throw new IllegalArgumentException("재고 수량이 부족합니다. 현재 재고: " + this.currentQuantity);
        }
        this.currentQuantity -= quantity;
    }

    public void update(String name, String category, int price, int minStock, String unit) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.minStock = minStock;
        this.unit = unit != null ? unit : "개";
    }

    public boolean isLowStock() {
        return this.minStock > 0 && this.currentQuantity <= this.minStock;
    }
}
