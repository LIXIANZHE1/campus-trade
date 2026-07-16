package com.trade.campus.service;

import com.trade.campus.common.BusinessException;
import com.trade.campus.entity.Order;
import com.trade.campus.entity.Product;
import com.trade.campus.mapper.OrderMapper;
import com.trade.campus.mapper.ProductMapper;
import com.trade.campus.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 订单服务单元测试 —— 覆盖状态机所有正常和异常路径
 *
 * 测试策略：
 *   使用 Mockito mock 掉 Mapper 层，只测 Service 层的逻辑
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Product onSaleProduct;
    private Product seller;

    @BeforeEach
    void setUp() {
        seller = new Product();
        // 在售商品
        onSaleProduct = new Product();
        onSaleProduct.setId(1L);
        onSaleProduct.setTitle("二手课本");
        onSaleProduct.setPrice(new BigDecimal("25.00"));
        onSaleProduct.setStatus(0); // 在售
        onSaleProduct.setSellerId(100L); // 卖家 ID
    }

    // ==================== 下单 ====================

    @Nested
    @DisplayName("下单 placeOrder")
    class PlaceOrder {

        @Test
        @DisplayName("正常下单成功")
        void shouldPlaceOrderSuccessfully() {
            when(productMapper.selectById(1L)).thenReturn(onSaleProduct);
            // insert 返回 1 表示成功
            when(orderMapper.insert(any(Order.class))).thenAnswer(invocation -> {
                Order o = invocation.getArgument(0);
                o.setId(10L); // 模拟自增 ID
                return 1;
            });

            Order order = orderService.placeOrder(1L, 200L);

            assertNotNull(order);
            assertEquals("PENDING", order.getStatus());
            assertEquals(1L, order.getProductId());
            assertEquals(200L, order.getBuyerId());
            assertEquals(100L, order.getSellerId());
            // 验证商品被标记为已售
            verify(productMapper).updateById(argThat(p -> p.getStatus() == 1));
        }

        @Test
        @DisplayName("商品不存在应抛异常")
        void shouldFailWhenProductNotExists() {
            when(productMapper.selectById(999L)).thenReturn(null);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.placeOrder(999L, 200L));
            assertEquals("商品不存在", ex.getMessage());
        }

        @Test
        @DisplayName("商品已售出应抛异常")
        void shouldFailWhenProductSold() {
            onSaleProduct.setStatus(1);
            when(productMapper.selectById(1L)).thenReturn(onSaleProduct);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.placeOrder(1L, 200L));
            assertEquals("商品已售出或已下架", ex.getMessage());
        }

        @Test
        @DisplayName("不能购买自己的商品")
        void shouldFailWhenBuyerIsSeller() {
            when(productMapper.selectById(1L)).thenReturn(onSaleProduct);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.placeOrder(1L, 100L)); // 买家 = 卖家
            assertEquals("不能购买自己的商品", ex.getMessage());
        }
    }

    // ==================== 卖家确认 ====================

    @Nested
    @DisplayName("卖家确认 confirm")
    class Confirm {

        private Order pendingOrder;

        @BeforeEach
        void setUp() {
            pendingOrder = new Order();
            pendingOrder.setId(1L);
            pendingOrder.setProductId(1L);
            pendingOrder.setBuyerId(200L);
            pendingOrder.setSellerId(100L);
            pendingOrder.setStatus("PENDING");
        }

        @Test
        @DisplayName("卖家确认成功")
        void shouldConfirmSuccessfully() {
            when(orderMapper.selectById(1L)).thenReturn(pendingOrder);

            orderService.confirm(1L, 100L);

            verify(orderMapper).updateById(argThat(o -> "CONFIRMED".equals(o.getStatus())));
        }

        @Test
        @DisplayName("非卖家不能确认")
        void shouldFailWhenNotSeller() {
            when(orderMapper.selectById(1L)).thenReturn(pendingOrder);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.confirm(1L, 999L));
            assertEquals("只能确认自己卖出的订单", ex.getMessage());
        }

        @Test
        @DisplayName("非 PENDING 状态不能确认")
        void shouldFailWhenNotPending() {
            pendingOrder.setStatus("CONFIRMED");
            when(orderMapper.selectById(1L)).thenReturn(pendingOrder);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.confirm(1L, 100L));
            assertTrue(ex.getMessage().contains("只能确认待处理状态的订单"));
        }
    }

    // ==================== 确认收货 ====================

    @Nested
    @DisplayName("确认收货 complete")
    class Complete {

        private Order confirmedOrder;

        @BeforeEach
        void setUp() {
            confirmedOrder = new Order();
            confirmedOrder.setId(1L);
            confirmedOrder.setProductId(1L);
            confirmedOrder.setBuyerId(200L);
            confirmedOrder.setSellerId(100L);
            confirmedOrder.setStatus("CONFIRMED");
        }

        @Test
        @DisplayName("买家确认收货成功")
        void shouldCompleteSuccessfully() {
            when(orderMapper.selectById(1L)).thenReturn(confirmedOrder);

            orderService.complete(1L, 200L);

            verify(orderMapper).updateById(argThat(o -> "COMPLETED".equals(o.getStatus())));
        }

        @Test
        @DisplayName("非买家不能确认收货")
        void shouldFailWhenNotBuyer() {
            when(orderMapper.selectById(1L)).thenReturn(confirmedOrder);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.complete(1L, 999L));
            assertEquals("只能完成自己的订单", ex.getMessage());
        }

        @Test
        @DisplayName("非 CONFIRMED 状态不能完成")
        void shouldFailWhenNotConfirmed() {
            confirmedOrder.setStatus("PENDING");
            when(orderMapper.selectById(1L)).thenReturn(confirmedOrder);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.complete(1L, 200L));
            assertTrue(ex.getMessage().contains("只能完成已确认状态的订单"));
        }
    }

    // ==================== 取消订单 ====================

    @Nested
    @DisplayName("取消订单 cancel")
    class Cancel {

        private Order pendingOrder;

        @BeforeEach
        void setUp() {
            pendingOrder = new Order();
            pendingOrder.setId(1L);
            pendingOrder.setProductId(1L);
            pendingOrder.setBuyerId(200L);
            pendingOrder.setSellerId(100L);
            pendingOrder.setStatus("PENDING");
        }

        @Test
        @DisplayName("买家取消成功")
        void shouldCancelByBuyerSuccessfully() {
            when(orderMapper.selectById(1L)).thenReturn(pendingOrder);
            when(productMapper.selectById(1L)).thenReturn(onSaleProduct);

            orderService.cancel(1L, 200L);

            verify(orderMapper).updateById(argThat(o -> "CANCELLED".equals(o.getStatus())));
            // 验证商品恢复为在售
            verify(productMapper).updateById(argThat(p -> p.getStatus() == 0));
        }

        @Test
        @DisplayName("卖家取消成功")
        void shouldCancelBySellerSuccessfully() {
            when(orderMapper.selectById(1L)).thenReturn(pendingOrder);
            when(productMapper.selectById(1L)).thenReturn(onSaleProduct);

            orderService.cancel(1L, 100L);

            verify(orderMapper).updateById(argThat(o -> "CANCELLED".equals(o.getStatus())));
        }

        @Test
        @DisplayName("无关用户不能取消")
        void shouldFailWhenUnauthorized() {
            when(orderMapper.selectById(1L)).thenReturn(pendingOrder);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.cancel(1L, 999L));
            assertEquals("无权取消此订单", ex.getMessage());
        }

        @Test
        @DisplayName("非 PENDING 状态不能取消")
        void shouldFailWhenNotPending() {
            pendingOrder.setStatus("CONFIRMED");
            when(orderMapper.selectById(1L)).thenReturn(pendingOrder);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> orderService.cancel(1L, 200L));
            assertTrue(ex.getMessage().contains("只能取消待处理状态的订单"));
        }
    }
}
