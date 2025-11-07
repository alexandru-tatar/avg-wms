package com.hka.wms.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ShipRequest(
    @NotBlank String orderId,
    @NotBlank String carrier
) {}
