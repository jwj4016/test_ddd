package com.example.dddorder.order.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.dddorder.order.domain.Order;
import com.example.dddorder.order.domain.OrderRepository;
import com.example.dddorder.order.domain.OrderStatus;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 리포지토리를 가짜(Fake)로 바꿔 끼우면 응용 서비스도 스프링/DB 없이 테스트할 수 있다.
 * ← 서비스가 OrderRepository "인터페이스"(도메인 소유)에만 의존하기 때문에 가능한 일.
 *
 * 형식 검증(null, 빈 값)은 표현 계층의 Bean Validation이 담당하므로
 * 여기서는 테스트하지 않는다. → OrderControllerValidationTest
 */
class OrderServiceTest {

    private final FakeOrderRepository orderRepository = new FakeOrderRepository();
    private final OrderService orderService = new OrderService(orderRepository);

    @Test
    @DisplayName("주문하면 도메인 모델이 만들어져 리포지토리에 저장된다")
    void placeOrder() {
        orderService.placeOrder(new PlaceOrderRequest(List.of(
                new PlaceOrderRequest.OrderLineRequest("키보드", 30_000, 2))));

        Order saved = orderRepository.savedOrder;
        assertThat(saved).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(OrderStatus.ORDERED);
        assertThat(saved.getTotalAmount().getValue()).isEqualTo(60_000);
    }

    @Test
    @DisplayName("웹 계층(Bean Validation)을 거치지 않아도 도메인 규칙은 스스로를 지킨다")
    void domainRuleStillGuardsWithoutWebLayer() {
        // 서비스를 직접 호출하면 @Valid 검증이 없지만, "최소 1개" 규칙은 Order 안에 있으므로 막힌다.
        assertThatThrownBy(() -> orderService.placeOrder(new PlaceOrderRequest(List.of())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("최소 1개");
    }

    private static class FakeOrderRepository implements OrderRepository {

        private Order savedOrder;

        @Override
        public Order save(Order order) {
            this.savedOrder = order;
            return order;
        }

        @Override
        public Optional<Order> findById(Long id) {
            return Optional.ofNullable(savedOrder);
        }
    }
}
