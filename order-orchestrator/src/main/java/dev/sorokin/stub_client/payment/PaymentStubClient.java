package dev.sorokin.stub_client.payment;

import dev.sorokin.api.payment.AuthorizePaymentRequestDto;
import dev.sorokin.api.payment.AuthorizePaymentResponseDto;
import dev.sorokin.api.payment.CapturePaymentRequestDto;
import dev.sorokin.api.payment.CapturePaymentResponseDto;
import dev.sorokin.exception.PaymentServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import jakarta.annotation.PostConstruct;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentStubClient {

    private final RestTemplate restTemplate;

    @Value("${payment.stub.base-url}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Payment stub base-url must be configured");
        }
        log.info("PaymentStubClient initialized with baseUrl: {}", baseUrl);
    }

    public AuthorizePaymentResponseDto authorize(AuthorizePaymentRequestDto request) {
        log.info("Authorizing payment for customer: {}", request.customerId());

        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl(baseUrl)
                    .path("/payment/authorize")
                    .build()
                    .toUriString();

            log.debug("Calling payment authorize endpoint: {}", url);

            AuthorizePaymentResponseDto response = restTemplate.postForObject(
                    url,
                    request,
                    AuthorizePaymentResponseDto.class
            );

            log.info("Payment authorization response received for customer {}: status={}",
                    request.customerId(), response != null ? response.status() : "null");
            return response;

        } catch (RestClientException e) {
            log.error("Payment authorization failed for customer {}: {}",
                    request.customerId(), e.getMessage(), e);
            throw new PaymentServiceException(
                    "Payment authorization failed: " + e.getMessage(),
                    request.customerId(),
                    e
            );
        }
    }

    public CapturePaymentResponseDto capture(CapturePaymentRequestDto request) {
        log.info("Capturing payment for customer: {}", request.customerId());

        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl(baseUrl)
                    .path("/payment/capture")
                    .build()
                    .toUriString();

            log.debug("Calling payment capture endpoint: {}", url);

            CapturePaymentResponseDto response = restTemplate.postForObject(
                    url,
                    request,
                    CapturePaymentResponseDto.class
            );

            log.info("Payment capture response received for customer {}: status={}",
                    request.customerId(), response != null ? response.status() : "null");
            return response;

        } catch (RestClientException e) {
            log.error("Payment capture failed for customer {}: {}",
                    request.customerId(), e.getMessage(), e);
            throw new PaymentServiceException(
                    "Payment capture failed: " + e.getMessage(),
                    request.customerId(),
                    e
            );
        }
    }
}