package com.example.dddorder.order.application;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;

/**
 * 응용 계층의 입력 DTO. 외부(웹)의 요청 형태와 도메인 모델을 분리한다.
 *
 * 검증 책임의 분리:
 * - "요청 형식이 온전한가"(null, 빈 값, 음수)는 Bean Validation이 경계에서 걸러
 *   400 Bad Request로 응답한다. ← 표현/응용 계층의 관심사
 * - "비즈니스 규칙에 맞는가"(배송 후 취소 불가 등)는 여전히 도메인 모델이 검증한다.
 * - 도메인 생성자의 방어 코드(OrderLine, Money의 검증)는 그대로 둔다.
 *   웹이 아닌 다른 경로로 도메인을 사용해도 항상 유효함을 보장하는 최후의 방어선이다.
 */
public record PlaceOrderRequest(
        @NotEmpty(message = "주문 라인이 최소 1개는 있어야 합니다.")
        // @NotNull: null 항목 차단(@Valid는 null 항목을 건너뜀), @Valid: 항목 내부 필드까지 검증
        List<@NotNull @Valid OrderLineRequest> orderLines
) {

    public record OrderLineRequest(
            @NotBlank(message = "상품명은 비어 있을 수 없습니다.")
            String productName,

            @PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
            long price,

            @Positive(message = "수량은 1개 이상이어야 합니다.")
            int quantity
    ) {
    }
}
