package com.example.dddorder.order.presentation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.dddorder.order.application.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 표현 계층만 띄워서(@WebMvcTest) Bean Validation이 경계에서
 * 잘못된 요청을 400으로 걸러내는지 확인한다.
 * 도메인 규칙 테스트(OrderTest)와 형식 검증 테스트가 계층별로 나뉜다.
 */
@WebMvcTest(OrderController.class)
class OrderControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService; // 표현 계층 테스트이므로 서비스는 가짜로 대체

    private static final String VALID_LINE = """
            { "productName": "키보드", "price": 30000, "quantity": 1 }
            """;

    @Test
    @DisplayName("정상 요청은 201 Created")
    void validRequest() throws Exception {
        postOrder("{ \"orderLines\": [" + VALID_LINE + "] }")
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("주문 라인이 비어 있으면 400 Bad Request")
    void emptyOrderLines() throws Exception {
        postOrder("{ \"orderLines\": [] }")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("주문 라인이 없으면(null) 400 Bad Request")
    void nullOrderLines() throws Exception {
        postOrder("{ }")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("주문 라인에 null 항목이 있으면 400 Bad Request")
    void nullOrderLineItem() throws Exception {
        postOrder("{ \"orderLines\": [ null ] }")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("상품명이 공백이면 400 Bad Request")
    void blankProductName() throws Exception {
        postOrder("""
                { "orderLines": [ { "productName": " ", "price": 30000, "quantity": 1 } ] }
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("수량이 0이면 400 Bad Request")
    void zeroQuantity() throws Exception {
        postOrder("""
                { "orderLines": [ { "productName": "키보드", "price": 30000, "quantity": 0 } ] }
                """)
                .andExpect(status().isBadRequest());
    }

    private org.springframework.test.web.servlet.ResultActions postOrder(String body) throws Exception {
        return mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
