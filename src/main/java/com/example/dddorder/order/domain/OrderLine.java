package com.example.dddorder.order.domain;

import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * 밸류 오브젝트. 주문에 포함된 "한 줄"(상품 + 가격 + 수량)을 표현한다.
 *
 * - Order 애그리거트에 속하며, Order를 통해서만 접근/변경된다.
 * - 자기 데이터에 대한 계산(amount)은 자기가 한다. (묻지 말고 시켜라)
 */
@Embeddable
public class OrderLine {

    private String productName;
    private Money price;
    private int quantity;

    protected OrderLine() {
        // JPA가 사용하는 기본 생성자. 외부에서 쓰지 못하게 protected로 막는다.
    }

    public OrderLine(String productName, Money price, int quantity) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("상품명은 비어 있을 수 없습니다.");
        }
        if (price == null) {
            throw new IllegalArgumentException("가격은 필수입니다.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다: " + quantity);
        }
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    /** 이 주문 라인의 금액 = 가격 × 수량 */
    public Money amount() {
        return price.multiply(quantity);
    }

    public String getProductName() {
        return productName;
    }

    public Money getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderLine that)) return false;
        return quantity == that.quantity
                && Objects.equals(productName, that.productName)
                && Objects.equals(price, that.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productName, price, quantity);
    }
}
