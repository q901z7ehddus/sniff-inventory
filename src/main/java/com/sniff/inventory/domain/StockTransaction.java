package com.sniff.inventory.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
public class StockTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id")
    private Product product;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private int quantity;
    private String note;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @Builder
    public StockTransaction(Product product, TransactionType type, int quantity, String note) {
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.note = note;
    }
}
