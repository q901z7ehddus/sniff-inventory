package com.sniff.inventory.repository;


import com.sniff.inventory.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
public class ProductRepositoryTest {
    @Autowired
    ProductRepository productRepository;

    @Test
    void findAll() {
        Product saltBread = Product.builder()
                .name("소금빵")
                .category("베이커리")
                .currentQuantity(10)
                .build();


        productRepository.save(saltBread);
        List<Product> productList = productRepository.findAll();
        Product savedProduct = productList.get(0);

        assertThat(savedProduct.getName()).isEqualTo("소금빵");
        assertThat(savedProduct.getCurrentQuantity()).isEqualTo(10);

        System.out.println("===============================");
        System.out.println("DB에 저장된 간식 이름: " + savedProduct.getName());
        System.out.println("DB에 저장된 재고 수량: " + savedProduct.getCurrentQuantity());
        System.out.println("===============================");


    }
}
