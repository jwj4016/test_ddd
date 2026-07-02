package com.example.dddorder.order.domain;

import java.util.Optional;
import org.springframework.data.repository.Repository;

/**
 * 리포지토리 인터페이스는 "도메인" 패키지에 둔다.
 *
 * - 도메인 관점에서는 "주문을 저장하고 찾을 수 있다"는 요구사항만 존재한다.
 *   그것을 JPA로 하는지, 메모리로 하는지는 인프라의 관심사다.
 * - 실제 구현은 Spring Data JPA가 런타임에 만들어준다. (인프라가 도메인 인터페이스를 구현)
 * - 리포지토리는 애그리거트 루트(Order) 단위로만 만든다.
 *   OrderLineRepository 같은 건 만들지 않는다.
 */
public interface OrderRepository extends Repository<Order, Long> {

    Order save(Order order);

    Optional<Order> findById(Long id);
}
