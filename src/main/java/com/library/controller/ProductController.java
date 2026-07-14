package com.library.controller;

import com.library.dto.ProductRequest;
import com.library.entity.Product;
import com.library.interceptor.UserContext;
import com.library.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 *
 * 接口一览：
 *   GET    /api/product/list?page=1&size=10         ← 浏览在售商品
 *   GET    /api/product/search?keyword=键盘&category=数码 ← 搜索
 *   GET    /api/product/{id}                        ← 商品详情
 *   POST   /api/product/publish                     ← 发布商品（需登录）
 *   PUT    /api/product/{id}/off-shelf              ← 下架商品（需登录，只能下自己的）
 *   GET    /api/product/my                          ← 我发布的商品（需登录）
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /** 浏览所有在售商品（不需要登录） */
    @GetMapping("/list")
    public List<Product> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return productService.listOnSale(page, size);
    }

    /** 搜索商品 */
    @GetMapping("/search")
    public List<Product> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return productService.search(keyword, category, page, size);
    }

    /** 商品详情 */
    @GetMapping("/{id}")
    public Product detail(@PathVariable Long id) {
        return productService.findById(id);
    }

    /** 发布商品（需要登录） */
    @PostMapping("/publish")
    public Product publish(@RequestBody ProductRequest request) {
        Long userId = UserContext.getCurrentUserId();
        return productService.publish(request, userId);
    }

    /** 下架商品（需要登录） */
    @PutMapping("/{id}/off-shelf")
    public String offShelf(@PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        productService.offShelf(id, userId);
        return "下架成功";
    }

    /** 我发布的商品 */
    @GetMapping("/my")
    public List<Product> myProducts() {
        Long userId = UserContext.getCurrentUserId();
        return productService.myProducts(userId);
    }
}
