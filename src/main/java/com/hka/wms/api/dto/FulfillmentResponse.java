package com.hka.wms.api.dto;

import com.hka.wms.domain.FulfillmentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record FulfillmentResponse(
    String orderId,
    FulfillmentStatus status,
    List<Item> items,
    String trackingNumber,
    String carrier,
    Address address,
    Instant createdAt,
    Instant updatedAt
) {
  public record Item(String productId, String productName, Integer quantity) {}
  public record Address(String recipientName, String street, String postalCode, String city, String country) {}

  public record PackageSummary(BigDecimal weightKg, String dimensions, String status) {}
}
