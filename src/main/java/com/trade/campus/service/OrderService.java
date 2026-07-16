package com.trade.campus.service;

import com.trade.campus.entity.Order;
import java.util.List;

/**
 * 订单服务 —— 状态机逻辑（面试核心）
 */
public interface OrderService {

    /** 下单 */
    Order placeOrder(Long productId, Long buyerId);

    /** 卖家确认 */
    void confirm(Long orderId, Long sellerId);

    /** 买家确认收货（交易完成） */
    void complete(Long orderId, Long buyerId);

    /** 取消订单（只能取消 PENDING 状态的） */
    void cancel(Long orderId, Long userId);

    /** 我买的 */
    List<Order> myOrders(Long buyerId);

    /** 我卖的 */
    List<Order> mySales(Long sellerId);
}
