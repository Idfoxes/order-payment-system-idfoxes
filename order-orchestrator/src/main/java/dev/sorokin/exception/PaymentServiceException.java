package dev.sorokin.exception;

public class PaymentServiceException extends RuntimeException {
  private final Long customerId;

  public PaymentServiceException(String message, Long customerId, Throwable cause) {
    super(message, cause);
    this.customerId = customerId;
  }

  public Long getCustomerId() {
    return customerId;
  }
}