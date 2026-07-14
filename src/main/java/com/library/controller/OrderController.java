package com.library.controller;

import com.library.entity.Order;
import com.library.interceptor.UserContext;
import com.library.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器 —— 状态机接口
 *
 * 接口一览：
 *   POST   /api/order/place/{productId}       ← 下单
 *   PUT    /api/order/{id}/confirm            ← 卖家确认
 *   PUT    /api/order/{id}/complete           ← 买家确认收货
 *   PUT    /api/order/{id}/cancel             ← 取消订单
 *   GET    /api/order/my                      ← 我买到的
 *   GET    /api/order/my-sales                ← 我卖出的
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /** 下单 */
    @PostMapping("/place/{productId}")
    public Order placeOrder(@PathVariable Long productId) {
        Long buyerId = UserContext.getCurrentUserId();
        return orderService.placeOrder(productId, buyerId);
    }

    /** 卖家确认 */
    @PutMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id) {
        Long sellerId = UserContext.getCurrentUserId();
        orderService.confirm(id, sellerId);
        return "已确认";
    }

    /** 买家确认收货 */
    @PutMapping("/{id}/complete")
    public String complete(@PathVariable Long id) {
        Long buyerId = UserContext.getCurrentUserId();
        orderService.complete(id, buyerId);
        return "交易完成";
    }

    /** 取消订单 */
    @PutMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        orderService.cancel(id, userId);
        return "已取消";
    }

    /** 我买到的 */
    @GetMapping("/my")
    public List<Order> myOrders() {
        Long buyerId = UserContext.getCurrentUserId();
        return orderService.myOrders(buyerId);
    }

    /** 我卖出的 */
    @GetMapping("/my-sales")
    public List<Order> mySales() {
        Long sellerId = UserContext.getCurrentUserId();
        return orderService.mySales(sellerId);
    }
}
