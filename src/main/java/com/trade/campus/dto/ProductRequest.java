package com.trade.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 发布商品 / 修改商品的请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "商品标题不能为空")
    private String title;

    private String description;

    @Positive(message = "价格必须大于 0")
    private BigDecimal price;

    @NotBlank(message = "商品分类不能为空")
    private String category;
}
