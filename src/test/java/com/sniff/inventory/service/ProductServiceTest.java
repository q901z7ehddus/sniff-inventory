package com.sniff.inventory.service;


import com.sniff.inventory.domain.Product;
import com.sniff.inventory.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class ProductServiceTest {

    @Autowired
    ProductService productService;

    @Autowired
    ProductRepository productRepository;

    @Test
    void minus(){
        Product madeleine = Product.builder()
                .name("마들렌")
                .category("베이커리")
                .currentQuantity(10)
                .build();
        Product product = productRepository.save(madeleine);

        productService.decreaseProductStock(product.getId(), 3, null);

        Product updatedProduct = productRepository.findById(product.getId()).get();
        assertThat(updatedProduct.getCurrentQuantity()).isEqualTo(7);

        System.out.println(updatedProduct.getCurrentQuantity());
    }
    @Test
    void 재고_부족시_에러발생_테스트() {
        // 1. 준비: 재고가 5개인 휘낭시에를 DB에 저장합니다.
        Product financier = Product.builder()
                .name("휘낭시에")
                .category("구움과자")
                .currentQuantity(5)
                .build();
        Product savedProduct = productRepository.save(financier);

        // 2 & 3. 실행 및 검증: 5개밖에 없는데 10개를 차감하려고 시도하면, IllegalArgumentException 에러가 터져야 정상입니다!
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.decreaseProductStock(savedProduct.getId(), 10, null);
        });

        System.out.println("발생한 에러 메시지: " + exception.getMessage());
    }

}
