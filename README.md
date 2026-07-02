# DDD 학습용 예제: 주문(Order) 도메인

DDD(도메인 주도 설계)의 핵심 개념을 최소한의 코드로 보여주는 Spring Boot 프로젝트입니다.
"주문을 생성하고, 배송하고, 취소한다"는 아주 작은 도메인 하나만 다룹니다.

## 패키지 구조 = 계층 구조

```
com.example.dddorder.order
├── domain          ← 도메인 계층: 핵심 규칙. 다른 계층에 의존하지 않음
│   ├── Order.java            애그리거트 루트 (규칙의 집)
│   ├── OrderLine.java        밸류 오브젝트 (상품 + 가격 + 수량)
│   ├── Money.java            밸류 오브젝트 (돈)
│   ├── OrderStatus.java      주문 상태 enum
│   └── OrderRepository.java  리포지토리 "인터페이스" (구현은 인프라 몫)
├── application     ← 응용 계층: 유스케이스 조율 + 트랜잭션. 얇게 유지
│   ├── OrderService.java
│   ├── PlaceOrderRequest.java
│   └── OrderResponse.java
├── infrastructure  ← 인프라 계층: DB 등 기술 세부사항 격리
│   └── MoneyConverter.java
└── presentation    ← 표현 계층: HTTP ↔ DTO 변환만
    └── OrderController.java
```

의존 방향: `presentation → application → domain ← infrastructure`

```mermaid
flowchart TD
    Client([HTTP 클라이언트])
    subgraph presentation[표현 계층]
        Controller[OrderController]
    end
    subgraph application[응용 계층]
        Service[OrderService]
        DTO[PlaceOrderRequest / OrderResponse]
    end
    subgraph domain[도메인 계층 - 핵심]
        Order[Order 애그리거트 루트]
        VO[OrderLine / Money 밸류 오브젝트]
        RepoIf[OrderRepository 인터페이스]
    end
    subgraph infrastructure[인프라 계층]
        JPA[(Spring Data JPA + H2)]
        Converter[MoneyConverter]
    end

    Client -->|JSON| Controller
    Controller --> Service
    Service --> DTO
    Service --> Order
    Order --> VO
    Service --> RepoIf
    JPA -.구현.-> RepoIf
    Converter -.매핑.-> VO

    style domain fill:#e8f5e9,stroke:#2e7d32
    style Order fill:#c8e6c9,stroke:#2e7d32
```

화살표가 모두 **도메인(초록색)을 향하고**, 도메인에서 밖으로 나가는 실선 화살표가 없다는 점에 주목하세요.
인프라는 도메인의 인터페이스를 *구현*(점선)할 뿐입니다. 이것이 의존성 역전이자 DDD 계층 구조의 핵심입니다.

이 예제는 학습을 단순하게 하기 위해 **도메인 모델에 JPA 애노테이션을 직접 붙인 실용형 구조**입니다.
따라서 도메인 패키지가 `jakarta.persistence`와 Spring Data의 리포지토리 타입에는 의존합니다.
다만 비즈니스 흐름 관점에서는 표현/응용/인프라 계층의 구현 세부사항이 도메인 규칙 안으로 들어오지 않도록 분리했습니다.

## 이 예제가 보여주는 DDD 핵심 개념

| 개념 | 코드 | 요점 |
|---|---|---|
| 애그리거트 루트 | `Order` | OrderLine은 Order를 통해서만 접근. 일관성의 경계 |
| 밸류 오브젝트 | `Money`, `OrderLine` | 식별자 없음, 불변, 값이 같으면 같은 것 |
| 엔티티 | `Order` | 식별자(id)로 구분되고 상태가 변함 |
| 리포지토리 | `OrderRepository` | 인터페이스는 domain에, 구현은 인프라(Spring Data JPA)에 |
| 도메인 규칙의 위치 | `Order.cancel()` | "배송 후 취소 불가"가 서비스가 아닌 **도메인 모델 안**에 있음 |
| 얇은 응용 서비스 | `OrderService` | 꺼내고 → 시키고 → 저장. 판단하지 않음 |
| 유비쿼터스 언어 | `placeOrder`, `ship`, `cancel` | 업무 용어가 그대로 메서드 이름 |
| 검증 책임의 분리 | `PlaceOrderRequest` | 형식 검증(Bean Validation)은 경계에서 400으로, 규칙 검증은 도메인에서 |

### 검증은 두 겹이다

- **형식 검증** (`@NotEmpty`, `@NotBlank`, `@Positive`): "요청이 온전한가". `@Valid`가 붙은
  컨트롤러 경계에서 걸러져 400 Bad Request로 응답한다. → `PlaceOrderRequest`
- **규칙 검증**: "비즈니스로 허용되는가". 도메인 모델이 검증한다. → `Order.cancel()` 등
- 도메인 생성자의 방어 코드(`OrderLine`, `Money`)는 그대로 둔다. 웹이 아닌 경로로
  도메인을 사용해도 "항상 유효한 객체"를 보장하는 최후의 방어선이다. (중복이 아니라 역할이 다름)

### 안티패턴과 비교해 보기 (빈약한 도메인 모델)

DDD가 아닌 코드는 보통 이렇게 생겼습니다:

```java
// ❌ 규칙이 서비스에 있고, 엔티티는 getter/setter 뿐인 데이터 덩어리
public void cancelOrder(Long id) {
    Order order = repository.findById(id);
    if (order.getStatus() == OrderStatus.SHIPPED) {   // 규칙이 서비스에!
        throw new IllegalStateException(...);
    }
    order.setStatus(OrderStatus.CANCELED);            // setter로 상태 조작
}
```

이 프로젝트는 반대로 규칙을 `Order.cancel()` 안에 두었습니다.
그 덕분에 `OrderTest`처럼 **스프링/DB 없이 순수 자바로 규칙을 테스트**할 수 있습니다.

## 흐름 한눈에 보기

### 주문 생성 요청이 계층을 통과하는 과정

`POST /orders` 하나가 각 계층을 어떻게 지나가는지, 검증이 어디서 일어나는지를 보여줍니다.

```mermaid
sequenceDiagram
    autonumber
    actor C as 클라이언트
    participant Ctrl as OrderController<br/>(표현)
    participant Svc as OrderService<br/>(응용)
    participant Ord as Order<br/>(도메인)
    participant Repo as OrderRepository<br/>(인프라/JPA)

    C->>Ctrl: POST /orders (JSON)
    Note over Ctrl: @Valid — 형식 검증<br/>실패 시 여기서 400 반환
    Ctrl->>Svc: placeOrder(request)
    Svc->>Ord: new Order(orderLines)
    Note over Ord: 규칙 검증(최소 1개)<br/>+ 총액 계산 + 상태 ORDERED
    Ord-->>Svc: order
    Svc->>Repo: save(order)
    Repo-->>Svc: 저장된 order (id 부여)
    Svc-->>Ctrl: orderId
    Ctrl-->>C: 201 Created (Location: /orders/{id})
```

### 주문 상태 전이 (도메인 규칙)

`Order`가 스스로 지키는 상태 머신입니다. 화살표에 없는 전이는 예외로 막힙니다.

```mermaid
stateDiagram-v2
    [*] --> ORDERED: 주문 생성 (new Order)
    ORDERED --> SHIPPED: ship()
    ORDERED --> CANCELED: cancel()
    SHIPPED --> [*]
    CANCELED --> [*]

    note right of SHIPPED
        배송 후 cancel() → 예외
        (취소할 수 없습니다)
    end note
    note right of CANCELED
        취소 후 ship() → 예외
        (배송할 수 없습니다)
    end note
```

## 실행 방법

```bash
# 도메인 테스트 실행 (스프링 없이 도는 순수 단위 테스트 포함)
./gradlew test

# 서버 실행 (http://localhost:8080)
./gradlew bootRun
```

## API 사용해 보기

```bash
# 1. 주문 생성
curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" -d '{
  "orderLines": [
    { "productName": "키보드", "price": 30000, "quantity": 2 },
    { "productName": "마우스", "price": 20000, "quantity": 1 }
  ]
}'

# 2. 주문 조회 → totalAmount: 80000, status: ORDERED
curl http://localhost:8080/orders/1

# 3. 배송 시작
curl -X POST http://localhost:8080/orders/1/ship

# 4. 취소 시도 → 500 에러 (배송 시작 후에는 취소 불가 = 도메인 규칙이 막음)
curl -X POST http://localhost:8080/orders/1/cancel
```

PowerShell에서는:

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/orders -ContentType "application/json" -Body '{
  "orderLines": [
    { "productName": "키보드", "price": 30000, "quantity": 2 },
    { "productName": "마우스", "price": 20000, "quantity": 1 }
  ]
}'
Invoke-RestMethod http://localhost:8080/orders/1
```

## 읽는 순서 추천

1. `domain/Money.java` — 밸류 오브젝트가 뭔지
2. `domain/Order.java` — 애그리거트와 도메인 규칙 (가장 중요)
3. `domain/OrderRepository.java` — 왜 인터페이스가 domain에 있는지
4. `application/OrderService.java` — 응용 서비스가 왜 얇은지
5. `OrderTest.java` — 규칙을 도메인에 두면 테스트가 얼마나 쉬운지
6. `PlaceOrderRequest.java` + `OrderControllerValidationTest.java` — 형식 검증과 규칙 검증의 분리

## 다음 학습 단계

이 예제에서 단순화를 위해 뺀 것들입니다. 하나씩 추가해 보며 학습을 확장해 보세요.

- **도메인 이벤트**: 주문 취소 시 `OrderCanceledEvent` 발행 → 환불 처리 분리
- **애그리거트 간 참조**: `Member`, `Product` 애그리거트를 만들고 객체 참조 대신 ID로 참조하기
- **바운디드 컨텍스트**: 주문 컨텍스트와 배송 컨텍스트 분리
- **도메인 서비스**: 여러 애그리거트에 걸친 규칙(예: 할인 계산)을 두는 곳
- **예외 처리**: `@RestControllerAdvice`로 도메인 예외(`IllegalStateException` 등)를
  적절한 HTTP 상태 코드(409 등)로 변환 — 지금은 도메인 규칙 위반이 500으로 나간다
- **도메인 모델과 영속성 모델의 분리**: 아래 참고

## 참고: 도메인 객체가 곧 JPA 엔티티인 것에 대하여

이 예제는 `Order`·`OrderLine`에 JPA 애노테이션(`@Entity`, `@Embeddable` 등)을 직접 붙인
**통합 방식**입니다. 순수 DDD 이론상 "도메인은 어떤 기술에도 의존하지 않아야 한다"는 원칙에는
어긋나지만, 다음을 지키면 실무에서도 널리 쓰이는 실용적 선택입니다.

- 도메인 규칙이 밖으로 새지 않는다 (`cancel()`, `ship()`이 `Order` 안에 있음)
- setter 없이 캡슐화가 유지된다 (JPA용 기본 생성자만 `protected`로 열어둠)
- 불변식이 생성 시점에 보장된다 (`OrderLine`, `Money` 생성자 검증)
- JPA 기술 세부는 격리한다 (`MoneyConverter`를 `infrastructure`로 분리)

JPA 애노테이션은 로직이 아니라 **선언적 매핑 메타데이터**에 가까워서, "도메인이 오염됐다"기보다
"매핑 힌트가 붙어있다"고 보는 시각이 많습니다.

**언제 분리해야 하나?** JPA 제약이 도메인 설계를 왜곡하거나(기본 생성자 강제, `final` 못 씀),
DB 스키마와 도메인의 모양이 크게 달라질 때입니다. 그때는 도메인 모델(애노테이션 0개)과
영속성 엔티티(`OrderJpaEntity`)를 분리하고 리포지토리 구현체에서 서로 매핑합니다.
대신 **매핑 코드가 늘어나는 비용**을 치르므로, 결제·정산처럼 복잡하고 오래 살아남을 핵심
도메인에만 적용하는 것이 좋습니다. CRUD성 도메인에 적용하면 과설계가 되기 쉽습니다.

추천 도서: 최범균, 『도메인 주도 개발 시작하기』 — 이 예제와 같은 스타일의 한국어 입문서
