package com.sniff.inventory.service;

import com.sniff.inventory.domain.Product;
import com.sniff.inventory.domain.StockTransaction;
import com.sniff.inventory.domain.TransactionType;
import com.sniff.inventory.repository.ProductRepository;
import com.sniff.inventory.repository.StockTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final StockTransactionRepository transactionRepository;

    @Transactional
    public void decreaseProductStock(Long productId, int quantity, String note) {
        Product product = findProduct(productId);
        product.removeStock(quantity);
        transactionRepository.save(StockTransaction.builder()
                .product(product)
                .type(TransactionType.OUT)
                .quantity(quantity)
                .note(note)
                .build());
    }

    @Transactional
    public void increaseProductStock(Long productId, int quantity, String note) {
        Product product = findProduct(productId);
        product.addStock(quantity);
        transactionRepository.save(StockTransaction.builder()
                .product(product)
                .type(TransactionType.IN)
                .quantity(quantity)
                .note(note)
                .build());
    }

    @Transactional
    public void addProduct(String name, String category, int price, int minStock, String unit) {
        productRepository.save(Product.builder()
                .name(name)
                .category(category)
                .price(price)
                .minStock(minStock)
                .unit(unit)
                .currentQuantity(0)
                .build());
    }

    @Transactional
    public void updateProduct(Long id, String name, String category, int price, int minStock, String unit) {
        findProduct(id).update(name, category, price, minStock, unit);
    }

    @Transactional
    public void deleteProduct(Long id) {
        transactionRepository.deleteByProductId(id);
        productRepository.deleteById(id);
    }

    public List<StockTransaction> getRecentTransactions() {
        return transactionRepository.findTop20ByOrderByCreatedAtDesc();
    }

    private Product findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다. ID: " + productId));
    }
}
