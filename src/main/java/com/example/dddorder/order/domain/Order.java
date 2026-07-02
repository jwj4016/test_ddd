package com.example.dddorder.order.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 애그리거트 루트(Aggregate Root).
 *
 * - Order와 OrderLine은 하나의 애그리거트다. 외부에서는 반드시 Order를 통해서만
 *   OrderLine에 접근한다. (일관성 경계)
 * - 도메인 규칙(취소는 배송 전에만 가능, 주문 라인은 최소 1개 등)이
 *   서비스가 아니라 이 클래스 안에 있다. ← DDD의 핵심
 * - setter가 없다. 상태 변경은 의미 있는 메서드(cancel, ship)로만 한다.
 */
@Entity
@Table(name = "orders") // ORDER는 SQL 예약어라 테이블명을 orders로 지정
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_line", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderLine> orderLines = new ArrayList<>();

    private Money totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    protected Order() {
        // JPA가 사용하는 기본 생성자
    }

    public Order(List<OrderLine> orderLines) {
        verifyAtLeastOneOrderLine(orderLines);
        this.orderLines = new ArrayList<>(orderLines);
        this.totalAmount = calculateTotalAmount(orderLines);
        this.status = OrderStatus.ORDERED;
    }

    /** 도메인 규칙: 주문은 최소 한 개 이상의 주문 라인을 가져야 한다. */
    private void verifyAtLeastOneOrderLine(List<OrderLine> orderLines) {
        if (orderLines == null || orderLines.isEmpty()) {
            throw new IllegalArgumentException("주문 라인이 최소 1개는 있어야 합니다.");
        }
    }

    private Money calculateTotalAmount(List<OrderLine> orderLines) {
        return orderLines.stream()
                .map(OrderLine::amount)
                .reduce(new Money(0), Money::add);
    }

    /** 도메인 규칙: 배송을 시작하기 전에만 취소할 수 있다. */
    public void cancel() {
        if (status == OrderStatus.SHIPPED) {
            throw new IllegalStateException("이미 배송이 시작된 주문은 취소할 수 없습니다.");
        }
        if (status == OrderStatus.CANCELED) {
            throw new IllegalStateException("이미 취소된 주문입니다.");
        }
        this.status = OrderStatus.CANCELED;
    }

    /** 도메인 규칙: 취소된 주문은 배송할 수 없다. */
    public void ship() {
        if (status == OrderStatus.CANCELED) {
            throw new IllegalStateException("취소된 주문은 배송할 수 없습니다.");
        }
        if (status == OrderStatus.SHIPPED) {
            throw new IllegalStateException("이미 배송이 시작된 주문입니다.");
        }
        this.status = OrderStatus.SHIPPED;
    }

    public Long getId() {
        return id;
    }

    /** 외부에서 리스트를 수정하지 못하도록 불변 뷰로 반환한다. */
    public List<OrderLine> getOrderLines() {
        return Collections.unmodifiableList(orderLines);
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
