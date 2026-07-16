package com.trade.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体
 *
 * status 状态：
 *   0 = 在售（可被购买）
 *   1 = 已售（交易完成）
 *   2 = 已下架（卖家撤回）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;       // 价格用 BigDecimal，不用 float/double（精度问题）
    private String category;
    private Integer status;         // 0=在售 1=已售 2=已下架
    private Long sellerId;          // 卖家
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
