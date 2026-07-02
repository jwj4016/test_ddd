package com.example.dddorder.order.presentation;

import com.example.dddorder.order.application.OrderResponse;
import com.example.dddorder.order.application.OrderService;
import com.example.dddorder.order.application.PlaceOrderRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 표현 계층(Presentation Layer).
 *
 * HTTP 요청/응답 변환만 담당한다. 비즈니스 판단은 하지 않고
 * 응용 서비스에 위임한다.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * @Valid: 요청 본문을 PlaceOrderRequest의 Bean Validation 규칙으로 검증한다.
     * 실패하면 서비스에 도달하기 전에 400 Bad Request로 응답한다.
     */
    @PostMapping
    public ResponseEntity<Void> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        Long orderId = orderService.placeOrder(request);
        return ResponseEntity.created(URI.create("/orders/" + orderId)).build();
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable Long orderId) {
        return orderService.getOrder(orderId);
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{orderId}/ship")
    public ResponseEntity<Void> shipOrder(@PathVariable Long orderId) {
        orderService.shipOrder(orderId);
        return ResponseEntity.ok().build();
    }
}
