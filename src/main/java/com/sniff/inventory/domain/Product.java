package com.sniff.inventory.domain;


import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // 간식 이름

    private String category; // 카테고리

    private int currentQuantity; // 현재 수량

    @Builder
    public Product(String name, String category, int currentQuantity) {
        this.name = name;
        this.category = category;
        this.currentQuantity = currentQuantity;
    }

    public void addStock(int quantity) {
        this.currentQuantity += quantity;
    }

    public void removeStock(int quantity) {
        int resetStock = this.currentQuantity -= quantity;
        if (resetStock < 0) {
            throw new IllegalArgumentException("재고 수량은 0보다 작을 수 없습니다." + this.currentQuantity);
        }
        this.currentQuantity = resetStock;
    }

}
