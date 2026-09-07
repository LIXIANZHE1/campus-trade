package com.trade.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trade.campus.common.BusinessException;
import com.trade.campus.entity.Order;
import com.trade.campus.entity.Product;
import com.trade.campus.mapper.OrderMapper;
import com.trade.campus.mapper.ProductMapper;
import com.trade.campus.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 订单服务实现 —— 核心：状态机 + 事务
 *
 * 面试重点：
 *   1. @Transactional 保证"下单"和"扣库存"要么同时成功，要么同时失败
 *   2. 状态机设计：每个状态只能走到特定的下一个状态
 *   3. 权限校验：只能操作自己的订单
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    @Transactional // 事务：下单 + 改商品状态，原子操作
    public Order placeOrder(Long productId, Long buyerId) {
        // 1. 查商品
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStatus() != 0) {
            throw new BusinessException("商品已售出或已下架");
        }
        if (product.getSellerId().equals(buyerId)) {
            throw new BusinessException("不能购买自己的商品");
        }

        // 2. 创建订单
        Order order = new Order();
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setStatus("PENDING");
        orderMapper.insert(order);

        // 3. 更新商品状态为"已售"
        product.setStatus(1);
        productMapper.updateById(product);

        return order;
    }

    @Override
    public void confirm(Long orderId, Long sellerId) {
        Order order = getOrder(orderId);
        if (!order.getSellerId().equals(sellerId)) {
            throw new BusinessException("只能确认自己卖出的订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只能确认待处理状态的订单，当前状态：" + order.getStatus());
        }
        order.setStatus("CONFIRMED");
        orderMapper.updateById(order);
    }

    @Override
    public void complete(Long orderId, Long buyerId) {
        Order order = getOrder(orderId);
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException("只能完成自己的订单");
        }
        if (!"CONFIRMED".equals(order.getStatus())) {
            throw new BusinessException("只能完成已确认状态的订单，当前状态：" + order.getStatus());
        }
        order.setStatus("COMPLETED");
        orderMapper.updateById(order);
    }

    @Override
    @Transactional // 事务：取消订单 + 恢复商品在售，原子操作
    public void cancel(Long orderId, Long userId) {
        Order order = getOrder(orderId);
        // 买家或卖家都可以取消
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException("无权取消此订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只能取消待处理状态的订单，当前状态：" + order.getStatus());
        }

        order.setStatus("CANCELLED");
        orderMapper.updateById(order);

        // 取消后恢复商品为"在售"
        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            product.setStatus(0);
            productMapper.updateById(product);
        }
    }

    @Override
    public List<Order> myOrders(Long buyerId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, buyerId)
               .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    public List<Order> mySales(Long sellerId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSellerId, sellerId)
               .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    private Order getOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }
}
