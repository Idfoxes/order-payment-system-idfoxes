package dev.sorokin.stub_client;

import dev.sorokin.api.warehouse.CalculatePricingRequestDto;
import dev.sorokin.api.warehouse.CalculatePricingResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class WarehouseStubClient {

    private final RestTemplate restTemplate;

    @Value("${payment.stub.base-url}")
    private String baseUrl;

    public BigDecimal calculatePrice(CalculatePricingRequestDto request) {
        try {
            CalculatePricingResponseDto response = restTemplate.postForObject(
                    baseUrl + "/warehouse/calculate-price",
                    request,
                    CalculatePricingResponseDto.class
            );
            return response != null ? response.finalAmount() : null;
        } catch (RestClientException e) {
            throw new RuntimeException("Warehouse price calculation failed: " + e.getMessage(), e);
        }
    }
}