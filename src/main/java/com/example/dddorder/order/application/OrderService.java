package com.example.dddorder.order.application;

import com.example.dddorder.order.domain.Money;
import com.example.dddorder.order.domain.Order;
import com.example.dddorder.order.domain.OrderLine;
import com.example.dddorder.order.domain.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 응용 서비스(Application Service).
 *
 * 역할은 딱 세 가지: ① 리포지토리에서 애그리거트를 꺼내고
 * ② 도메인 객체에 일을 시키고 ③ 트랜잭션을 관리한다.
 *
 * 여기에 if(배송중이면 취소 불가) 같은 도메인 규칙을 쓰기 시작하면
 * 규칙이 여기저기 흩어진다. 규칙은 항상 도메인 모델(Order)에 둔다.
 * → 응용 서비스는 "얇게" 유지한다.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * 요청 형식 검증(null, 빈 값)은 표현 계층의 Bean Validation(@Valid)이 이미 끝냈다.
     * 여기서는 DTO → 도메인 변환과 유스케이스 조율만 한다.
     */
    @Transactional
    public Long placeOrder(PlaceOrderRequest request) {
        List<OrderLine> orderLines = request.orderLines().stream()
                .map(this::toOrderLine)
                .toList();
        Order order = new Order(orderLines);
        return orderRepository.save(order).getId();
    }

    private OrderLine toOrderLine(PlaceOrderRequest.OrderLineRequest line) {
        return new OrderLine(
                line.productName(),
                new Money(line.price()),
                line.quantity());
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = findOrder(orderId);
        order.cancel(); // 규칙 검증은 도메인이 한다. 서비스는 시키기만 한다.
        // @Transactional 덕분에 변경 감지(dirty checking)로 자동 저장된다.
    }

    @Transactional
    public void shipOrder(Long orderId) {
        Order order = findOrder(orderId);
        order.ship();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        return OrderResponse.from(findOrder(orderId));
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문이 없습니다: " + orderId));
    }
}
