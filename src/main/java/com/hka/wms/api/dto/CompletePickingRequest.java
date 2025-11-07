package com.hka.wms.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CompletePickingRequest(
    @NotBlank String orderId
) {}
