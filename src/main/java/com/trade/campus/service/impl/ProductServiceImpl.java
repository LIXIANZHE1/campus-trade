package com.trade.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.trade.campus.common.BusinessException;
import com.trade.campus.dto.ProductRequest;
import com.trade.campus.entity.Product;
import com.trade.campus.mapper.ProductMapper;
import com.trade.campus.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Product publish(ProductRequest request, Long sellerId) {
        Product product = new Product();
        product.setTitle(request.getTitle());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setSellerId(sellerId);
        product.setStatus(0); // 0 = 在售
        productMapper.insert(product);
        return product;
    }

    @Override
    public void offShelf(Long productId, Long userId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException("只能下架自己的商品");
        }
        product.setStatus(2); // 2 = 已下架
        productMapper.updateById(product);
    }

    @Override
    public List<Product> listOnSale(int page, int size) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 0)        // 只查在售
               .orderByDesc(Product::getCreateTime); // 最新在前
        Page<Product> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.getRecords();
    }

    @Override
    public List<Product> search(String keyword, String category, int page, int size) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 0); // 只搜在售

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(Product::getTitle, keyword)
                    .or()
                    .like(Product::getDescription, keyword));
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Product::getCategory, category);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        Page<Product> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.getRecords();
    }

    @Override
    public Product findById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    @Override
    public List<Product> myProducts(Long sellerId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getSellerId, sellerId)
               .orderByDesc(Product::getCreateTime);
        return productMapper.selectList(wrapper);
    }
}
