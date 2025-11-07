package com.hka.wms.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PackRequest(
    @NotBlank String orderId,
    @Positive BigDecimal weightKg,
    String dimensions
) {}
