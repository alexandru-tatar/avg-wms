package com.hka.wms.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateFulfillmentRequest(
    @NotBlank String orderId,
    @NotEmpty List<@Valid Item> items,
    @Valid Address address
) {
  public record Item(
      @NotBlank String productId,
      String productName,
      @jakarta.validation.constraints.Positive int quantity
  ) {}

  public record Address(
      @NotBlank String recipientName,
      @NotBlank String street,
      @NotBlank String postalCode,
      @NotBlank String city,
      @NotBlank String country
  ) {}
}
