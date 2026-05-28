package com.sniff.inventory.controller;

import com.sniff.inventory.domain.Product;
import com.sniff.inventory.repository.ProductRepository;
import com.sniff.inventory.service.ProductService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductService productService;

    @PostConstruct
    public void init() {
        if (productRepository.count() == 0) {
            productRepository.save(Product.builder().name("소금빵").category("베이커리").currentQuantity(15).minStock(5).price(3500).unit("개").build());
            productRepository.save(Product.builder().name("휘낭시에").category("구움과자").currentQuantity(8).minStock(5).price(2500).unit("개").build());
            productRepository.save(Product.builder().name("에그타르트").category("구움과자").currentQuantity(3).minStock(5).price(4000).unit("개").build());
        }
    }

    @GetMapping("/")
    public String showInventory(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            Model model) {

        String searchParam = (search != null && !search.isBlank()) ? search : null;
        String categoryParam = (category != null && !category.isBlank()) ? category : null;

        List<Product> products = productRepository.searchProducts(searchParam, categoryParam);
        List<Product> allProducts = productRepository.findAll();
        long lowStockCount = allProducts.stream().filter(Product::isLowStock).count();
        int totalStock = allProducts.stream().mapToInt(Product::getCurrentQuantity).sum();

        model.addAttribute("products", products);
        model.addAttribute("categories", productRepository.findAllCategories());
        model.addAttribute("recentTransactions", productService.getRecentTransactions());
        model.addAttribute("totalProducts", allProducts.size());
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("totalStock", totalStock);
        model.addAttribute("currentSearch", search);
        model.addAttribute("currentCategory", category);

        return "inventory";
    }

    @PostMapping("/products/{id}/decrease")
    public String decreaseStock(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int quantity,
            @RequestParam(required = false) String note,
            RedirectAttributes redirectAttributes) {
        try {
            productService.decreaseProductStock(id, quantity, note);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/products/{id}/increase")
    public String increaseStock(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int quantity,
            @RequestParam(required = false) String note,
            RedirectAttributes redirectAttributes) {
        try {
            productService.increaseProductStock(id, quantity, note);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/products")
    public String addProduct(
            @RequestParam String name,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "0") int price,
            @RequestParam(defaultValue = "0") int minStock,
            @RequestParam(defaultValue = "개") String unit,
            RedirectAttributes redirectAttributes) {
        try {
            productService.addProduct(name, category, price, minStock, unit);
            redirectAttributes.addFlashAttribute("successMessage", "'" + name + "' 상품이 추가되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/products/{id}/edit")
    public String editProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "0") int price,
            @RequestParam(defaultValue = "0") int minStock,
            @RequestParam(defaultValue = "개") String unit,
            RedirectAttributes redirectAttributes) {
        try {
            productService.updateProduct(id, name, category, price, minStock, unit);
            redirectAttributes.addFlashAttribute("successMessage", "상품 정보가 수정되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "상품이 삭제되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/";
    }
}
