package com.example.dddorder.order.application;

import com.example.dddorder.order.domain.Order;
import java.util.List;

/**
 * 응용 계층의 출력 DTO. 도메인 객체(엔티티)를 밖으로 직접 노출하지 않는다.
 */
public record OrderResponse(
        Long id,
        String status,
        long totalAmount,
        List<OrderLineResponse> orderLines
) {

    public record OrderLineResponse(String productName, long price, int quantity, long amount) {
    }

    public static OrderResponse from(Order order) {
        List<OrderLineResponse> lines = order.getOrderLines().stream()
                .map(line -> new OrderLineResponse(
                        line.getProductName(),
                        line.getPrice().getValue(),
                        line.getQuantity(),
                        line.amount().getValue()))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getTotalAmount().getValue(),
                lines);
    }
}
