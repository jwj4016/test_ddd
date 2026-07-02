package com.example.dddorder.order.domain;

/**
 * 주문 상태. 유비쿼터스 언어(도메인 전문가와 개발자가 함께 쓰는 용어)를 코드로 표현한다.
 */
public enum OrderStatus {
    ORDERED,   // 주문 완료
    SHIPPED,   // 배송 중
    CANCELED   // 주문 취소
}
