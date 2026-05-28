package com.sniff.inventory.repository;

import com.sniff.inventory.domain.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    List<StockTransaction> findTop20ByOrderByCreatedAtDesc();

    void deleteByProductId(Long productId);
}
