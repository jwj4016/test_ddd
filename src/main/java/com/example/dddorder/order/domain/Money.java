package com.example.dddorder.order.domain;

import java.util.Objects;

/**
 * 밸류 오브젝트(Value Object).
 *
 * - "돈"이라는 개념을 long 대신 타입으로 표현한다. (의미가 코드에 드러남)
 * - 불변(immutable): 값을 바꾸는 게 아니라 새 객체를 만들어 반환한다.
 * - 식별자가 없고, 값이 같으면 같은 것으로 취급한다. (equals/hashCode)
 */
public class Money {

    private final long value;

    public Money(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("금액은 0 이상이어야 합니다: " + value);
        }
        this.value = value;
    }

    public Money add(Money other) {
        return new Money(this.value + other.value);
    }

    public Money multiply(int multiplier) {
        return new Money(this.value * multiplier);
    }

    public long getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money money)) return false;
        return value == money.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value + "원";
    }
}
