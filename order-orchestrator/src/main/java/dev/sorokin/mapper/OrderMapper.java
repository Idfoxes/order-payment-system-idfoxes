package dev.sorokin.mapper;

import dev.sorokin.dto.OrderDto;
import dev.sorokin.domain.order.OrderEntity;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderDto toDto(OrderEntity order) {
        if (order == null) {
            return null;
        }

        return OrderDto.builder()
                .id(order.getId())
                .address(order.getAddress())
                .clientEstimate(order.getClientEstimate())
                .finalAmount(order.getFinalAmount())
                .authorizedAmount(order.getAuthorizedAmount())
                .capturedAmount(order.getCapturedAmount())
                .paymentStatus(order.getPaymentStatus() != null ?
                        order.getPaymentStatus().name() : null)
                .failureReason(order.getFailureReason())
                .build();
    }
}