package com.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCancelControllerTest {

    @Mock
    OrderService orderService;

    @InjectMocks
    OrderCancelController controller;

    @Test
    void returnsRefundFromOrderService() {
        CancelRequest request = new CancelRequest(7L, "단순 변심");
        OrderResponse order = new OrderResponse();
        when(orderService.cancelOrder(1L, request)).thenReturn(26000);
        when(orderService.findOrder(1L)).thenReturn(order);

        Map<String, Object> result = controller.cancelOrder(1L, request);

        assertThat(result.get("refundAmount")).isEqualTo(26000);
        assertThat(result.get("order")).isSameAs(order);
    }
}
