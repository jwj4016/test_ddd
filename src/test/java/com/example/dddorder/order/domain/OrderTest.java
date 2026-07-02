package com.example.dddorder.order.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 도메인 규칙이 도메인 모델 안에 있으면 이렇게
 * 스프링도 DB도 없이 순수한 자바만으로 빠르게 테스트할 수 있다.
 * ← 도메인 로직을 도메인에 두었을 때 얻는 가장 큰 실익 중 하나.
 */
class OrderTest {

    private Order orderOf(OrderLine... lines) {
        return new Order(List.of(lines));
    }

    @Test
    @DisplayName("주문을 생성하면 총액이 계산되고 상태는 ORDERED다")
    void placeOrder() {
        Order order = orderOf(
                new OrderLine("키보드", new Money(30_000), 2),
                new OrderLine("마우스", new Money(20_000), 1));

        assertThat(order.getTotalAmount()).isEqualTo(new Money(80_000));
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ORDERED);
    }

    @Test
    @DisplayName("주문 라인이 없으면 주문을 생성할 수 없다")
    void orderRequiresAtLeastOneLine() {
        assertThatThrownBy(() -> new Order(List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("최소 1개");
    }

    @Test
    @DisplayName("배송 전에는 주문을 취소할 수 있다")
    void cancelBeforeShipping() {
        Order order = orderOf(new OrderLine("키보드", new Money(30_000), 1));

        order.cancel();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELED);
    }

    @Test
    @DisplayName("배송이 시작된 주문은 취소할 수 없다")
    void cannotCancelAfterShipping() {
        Order order = orderOf(new OrderLine("키보드", new Money(30_000), 1));
        order.ship();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("취소할 수 없습니다");
    }

    @Test
    @DisplayName("이미 취소된 주문은 다시 취소할 수 없다")
    void cannotCancelCanceledOrder() {
        Order order = orderOf(new OrderLine("키보드", new Money(30_000), 1));
        order.cancel();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("이미 취소");
    }

    @Test
    @DisplayName("취소된 주문은 배송할 수 없다")
    void cannotShipCanceledOrder() {
        Order order = orderOf(new OrderLine("키보드", new Money(30_000), 1));
        order.cancel();

        assertThatThrownBy(order::ship)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("배송할 수 없습니다");
    }

    @Test
    @DisplayName("이미 배송이 시작된 주문은 다시 배송할 수 없다")
    void cannotShipShippedOrder() {
        Order order = orderOf(new OrderLine("키보드", new Money(30_000), 1));
        order.ship();

        assertThatThrownBy(order::ship)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("이미 배송");
    }

    @Test
    @DisplayName("주문 라인은 상품명과 가격이 필수다")
    void orderLineRequiresProductNameAndPrice() {
        assertThatThrownBy(() -> new OrderLine(" ", new Money(30_000), 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("상품명");

        assertThatThrownBy(() -> new OrderLine("키보드", null, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("가격");
    }

    @Test
    @DisplayName("Money는 값이 같으면 같은 객체로 취급된다 (밸류 오브젝트)")
    void moneyEquality() {
        assertThat(new Money(1_000)).isEqualTo(new Money(1_000));
        assertThat(new Money(1_000).add(new Money(500))).isEqualTo(new Money(1_500));
    }
}
