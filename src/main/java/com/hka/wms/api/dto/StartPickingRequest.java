package com.hka.wms.api.dto;

import jakarta.validation.constraints.NotBlank;

public record StartPickingRequest(
    @NotBlank String orderId,
    @NotBlank String assignee
) {}
