package com.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.demo.common.ApiException;
import com.demo.member.MemberResponse;
import com.demo.member.MemberService;
import com.demo.product.ProductService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderMapper orderMapper;

    @Mock
    OrderHistoryMapper orderHistoryMapper;

    @Mock
    ProductService productService;

    @Mock
    MemberService memberService;

    @InjectMocks
    OrderService orderService;

    @Test
    void refundKeepsCouponDiscount() {
        OrderResponse order = new OrderResponse();
        order.setItems(List.of(new OrderItem(1L, 2, 12000)));
        order.setCouponAmount(1000);

        assertThat(orderService.calculateRefund(order)).isEqualTo(24000 + 3000 - 1000);
    }

    @Test
    void refundSkipsShippingFeeOverFreeShippingLine() {
        OrderResponse order = new OrderResponse();
        order.setItems(List.of(new OrderItem(1L, 3, 12000)));

        assertThat(orderService.calculateRefund(order)).isEqualTo(36000);
    }

    @Test
    void createOrderRejectsUnknownProduct() {
        when(productService.findProductsByIds(List.of(9L))).thenReturn(Map.of());
        OrderRequest request = new OrderRequest(1L, null, 0, List.of(new OrderItem(9L, 1, 0)));

        assertThatThrownBy(() -> orderService.createOrder(request)).isInstanceOf(ApiException.class);
    }

    private static OrderResponse paidOrder(int couponAmount) {
        OrderResponse order = new OrderResponse();
        order.setId(1L);
        order.setMemberId(7L);
        order.setStatus("PAID");
        order.setCouponAmount(couponAmount);
        order.setItems(List.of(new OrderItem(3L, 2, 12000)));
        return order;
    }

    private static MemberResponse owner() {
        MemberResponse member = new MemberResponse();
        member.setId(7L);
        return member;
    }

    @Test
    void cancelOrderRefundsWithoutCouponDiscount() {
        when(orderMapper.selectOrder(1L)).thenReturn(paidOrder(1000));
        when(memberService.findMember(7L)).thenReturn(owner());

        int refund = orderService.cancelOrder(1L, new CancelRequest(7L, "단순 변심"));

        assertThat(refund).isEqualTo(24000 + 3000 - 1000);
        verify(orderMapper).updateStatus(1L, "CANCELED");
    }

    @Test
    void cancelOrderRejectsAlreadyCanceledOrder() {
        OrderResponse order = paidOrder(0);
        order.setStatus("CANCELED");
        when(orderMapper.selectOrder(1L)).thenReturn(order);
        when(memberService.findMember(7L)).thenReturn(owner());

        assertThatThrownBy(() -> orderService.cancelOrder(1L, new CancelRequest(7L, "단순 변심")))
                .isInstanceOf(ApiException.class);
        verify(orderMapper, never()).updateStatus(1L, "CANCELED");
    }

    @Test
    void cancelOrderStopsAtCancelLimit() {
        when(orderMapper.selectOrder(1L)).thenReturn(paidOrder(0));
        when(memberService.findMember(7L)).thenReturn(owner());
        when(orderMapper.countCanceledByMember(7L)).thenReturn(3);

        assertThatThrownBy(() -> orderService.cancelOrder(1L, new CancelRequest(7L, "단순 변심")))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void cancelableOrdersRejectUnknownSort() {
        assertThatThrownBy(() -> orderService.findCancelableOrders(7L, "o.id; DROP TABLE orders"))
                .isInstanceOf(ApiException.class);
        verify(orderMapper, never()).selectOrders(7L, "o.id; DROP TABLE orders");
    }
}
