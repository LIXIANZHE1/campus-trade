package com.trade.campus.controller;

import com.trade.campus.common.Result;
import com.trade.campus.entity.Order;
import com.trade.campus.interceptor.UserContext;
import com.trade.campus.service.OrderService;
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
    public Result<Order> placeOrder(@PathVariable Long productId) {
        Long buyerId = UserContext.getCurrentUserId();
        return Result.success("下单成功", orderService.placeOrder(productId, buyerId));
    }

    /** 卖家确认 */
    @PutMapping("/{id}/confirm")
    public Result<String> confirm(@PathVariable Long id) {
        Long sellerId = UserContext.getCurrentUserId();
        orderService.confirm(id, sellerId);
        return Result.success("已确认", null);
    }

    /** 买家确认收货 */
    @PutMapping("/{id}/complete")
    public Result<String> complete(@PathVariable Long id) {
        Long buyerId = UserContext.getCurrentUserId();
        orderService.complete(id, buyerId);
        return Result.success("交易完成", null);
    }

    /** 取消订单 */
    @PutMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        orderService.cancel(id, userId);
        return Result.success("已取消", null);
    }

    /** 我买到的 */
    @GetMapping("/my")
    public Result<List<Order>> myOrders() {
        Long buyerId = UserContext.getCurrentUserId();
        return Result.success(orderService.myOrders(buyerId));
    }

    /** 我卖出的 */
    @GetMapping("/my-sales")
    public Result<List<Order>> mySales() {
        Long sellerId = UserContext.getCurrentUserId();
        return Result.success(orderService.mySales(sellerId));
    }
}
