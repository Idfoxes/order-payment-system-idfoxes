package dev.sorokin.stub_client.warehouse;

import dev.sorokin.api.warehouse.CalculatePricingRequestDto;
import dev.sorokin.api.warehouse.CalculatePricingResponseDto;
import dev.sorokin.exception.WarehouseServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class WarehouseStubClient {

    private final RestTemplate restTemplate;

    @Value("${warehouse.stub.base-url}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Warehouse stub base-url must be configured");
        }
        log.info("WarehouseStubClient initialized with baseUrl: {}", baseUrl);
    }

    public BigDecimal calculatePrice(CalculatePricingRequestDto request) {
        log.info("Calculating price for order: {}", request.orderId());

        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl(baseUrl)
                    .path("/warehouse/calculate-price")
                    .build()
                    .toUriString();

            log.debug("Calling warehouse calculate price endpoint: {}", url);

            CalculatePricingResponseDto response = restTemplate.postForObject(
                    url,
                    request,
                    CalculatePricingResponseDto.class
            );

            if (response == null) {
                log.warn("Warehouse returned null response for order: {}", request.orderId());
                return null;
            }

            log.info("Warehouse price calculation response received for order {}: finalAmount={}",
                    request.orderId(), response.finalAmount());
            return response.finalAmount();

        } catch (RestClientException e) {
            log.error("Warehouse price calculation failed for order {}: {}",
                    request.orderId(), e.getMessage(), e);
            throw new WarehouseServiceException(
                    "Warehouse price calculation failed: " + e.getMessage(),
                    request.orderId(),
                    e
            );
        }
    }
}