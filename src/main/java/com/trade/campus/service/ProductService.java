package com.trade.campus.service;

import com.trade.campus.dto.ProductRequest;
import com.trade.campus.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 */
public interface ProductService {

    /** 发布商品 */
    Product publish(ProductRequest request, Long sellerId);

    /** 下架商品（只能下架自己的） */
    void offShelf(Long productId, Long userId);

    /** 查询所有在售商品（分页） */
    List<Product> listOnSale(int page, int size);

    /** 关键词搜索 + 分类筛选 */
    List<Product> search(String keyword, String category, int page, int size);

    /** 根据 ID 查询 */
    Product findById(Long id);

    /** 我发布的商品 */
    List<Product> myProducts(Long sellerId);
}
