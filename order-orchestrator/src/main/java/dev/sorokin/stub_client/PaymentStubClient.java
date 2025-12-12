package dev.sorokin.stub_client;

import dev.sorokin.api.payment.AuthorizePaymentRequestDto;
import dev.sorokin.api.payment.AuthorizePaymentResponseDto;
import dev.sorokin.api.payment.CapturePaymentRequestDto;
import dev.sorokin.api.payment.CapturePaymentResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class PaymentStubClient {

    private final RestTemplate restTemplate;

    @Value("${payment.stub.base-url}")
    private String baseUrl;

    public AuthorizePaymentResponseDto authorize(AuthorizePaymentRequestDto request) {
        try {
            return restTemplate.postForObject(
                    baseUrl + "/payment/authorize",
                    request,
                    AuthorizePaymentResponseDto.class
            );
        } catch (RestClientException e) {
            throw new RuntimeException("Payment authorization failed: " + e.getMessage(), e);
        }
    }

    public CapturePaymentResponseDto capture(CapturePaymentRequestDto request) {
        try {
            return restTemplate.postForObject(
                    baseUrl + "/payment/capture",
                    request,
                    CapturePaymentResponseDto.class
            );
        } catch (RestClientException e) {
            throw new RuntimeException("Payment capture failed: " + e.getMessage(), e);
        }
    }
}