package com.trade.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 订单实体 —— 对应 trade_order 表
 *
 * 状态机（面试重点）：
 *   PENDING   → 买家下单，等待卖家确认
 *   CONFIRMED → 卖家确认，等待交易完成
 *   COMPLETED → 买家确认收货，交易完成
 *   CANCELLED → 取消（只能从 PENDING 状态取消）
 *
 *   PENDING ──→ CONFIRMED ──→ COMPLETED
 *      │
 *      └──────→ CANCELLED
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("trade_order")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long buyerId;
    private Long sellerId;
    private String status;      // PENDING / CONFIRMED / COMPLETED / CANCELLED
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
