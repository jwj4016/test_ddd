package com.example.dddorder.order.infrastructure;

import com.example.dddorder.order.domain.Money;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 인프라 계층: Money 밸류 오브젝트를 DB 컬럼(BIGINT)으로 변환한다.
 *
 * "Money를 DB에 어떻게 저장할까"는 도메인의 관심사가 아니므로
 * 이런 기술적인 코드는 infrastructure 패키지에 격리한다.
 * autoApply = true 덕분에 도메인 코드에 JPA 변환 설정을 쓸 필요가 없다.
 */
@Converter(autoApply = true)
public class MoneyConverter implements AttributeConverter<Money, Long> {

    @Override
    public Long convertToDatabaseColumn(Money money) {
        return money == null ? null : money.getValue();
    }

    @Override
    public Money convertToEntityAttribute(Long value) {
        return value == null ? null : new Money(value);
    }
}
