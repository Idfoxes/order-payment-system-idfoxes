package dev.sorokin.exception;

import java.util.UUID;

public class WarehouseServiceException extends RuntimeException {
  private final UUID orderId;

  public WarehouseServiceException(String message, UUID orderId, Throwable cause) {
    super(message, cause);
    this.orderId = orderId;
  }

  public UUID getOrderId() {
    return orderId;
  }
}