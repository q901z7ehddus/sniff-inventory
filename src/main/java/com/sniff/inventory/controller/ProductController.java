package com.sniff.inventory.controller;

import com.sniff.inventory.domain.Product;
import com.sniff.inventory.repository.ProductRepository;
import com.sniff.inventory.service.ProductService; // ++ 추가된 부분 ++ (서비스 매니저 부르기)
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable; // ++ 추가된 부분 ++
import org.springframework.web.bind.annotation.PostMapping; // ++ 추가된 부분 ++
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductService productService; // ++ 추가된 부분 ++ (서비스 매니저 고용!)

    @PostConstruct
    public void init() {
        // ... (기존과 동일하게 두시면 됩니다) ...
        if (productRepository.count() == 0) {
            productRepository.save(Product.builder().name("소금빵").category("베이커리").currentQuantity(15).build());
            productRepository.save(Product.builder().name("휘낭시에").category("구움과자").currentQuantity(8).build());
            productRepository.save(Product.builder().name("에그타르트").category("구움과자").currentQuantity(3).build());
        }
    }

    @GetMapping("/")
    public String showInventory(Model model) {
        // ... (기존과 동일하게 두시면 됩니다) ...
        List<Product> products = productRepository.findAll();
        model.addAttribute("products", products);
        return "inventory";
    }

    // ++ 아래 두 개의 메서드를 새로 추가해 주세요! ++

    // 판매(차감) 버튼을 눌렀을 때 실행될 주소입니다.
    @PostMapping("/products/{id}/decrease")
    public String decreaseStock(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // 일단 매니저에게 1개 차감하라고 지시합니다.
            productService.decreaseProductStock(id, 1);
        } catch (IllegalArgumentException e) {
            // 만약 매니저가 에러 폭탄을 던지면 여기서 잡습니다! (try-catch)
            // 그리고 화면에 띄워줄 에러 메시지를 챙겨서 보냅니다.
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/";
    }
    // 생산(추가) 버튼을 눌렀을 때 실행될 주소입니다.
    @PostMapping("/products/{id}/increase")
    public String increaseStock(@PathVariable Long id) {
        productService.increaseProductStock(id, 1);
        return "redirect:/";
    }
}