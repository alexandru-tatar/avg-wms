package com.hka.wms.api;

import com.hka.wms.api.dto.*;
import com.hka.wms.domain.Fulfillment;
import com.hka.wms.domain.PackageEntity;
import com.hka.wms.service.FulfillmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.Optional;

@RestController
@RequestMapping("/wms/fulfillments")
@Validated
public class FulfillmentController {

  private static final String IDEMPOTENCY_HEADER = "Idempotency-Key";

  private final FulfillmentService service;

  public FulfillmentController(FulfillmentService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<FulfillmentResponse> create(@Valid @RequestBody CreateFulfillmentRequest request,
                                                    @RequestHeader(name = IDEMPOTENCY_HEADER, required = false) String key) {
    Fulfillment fulfillment = service.createFulfillment(request, key);
    return ResponseEntity.ok(toResponse(fulfillment));
  }

  @PostMapping("/start-picking")
  public ResponseEntity<FulfillmentResponse> startPicking(@Valid @RequestBody StartPickingRequest request) {
    return ResponseEntity.ok(toResponse(service.startPicking(request)));
  }

  @PostMapping("/complete-picking")
  public ResponseEntity<FulfillmentResponse> completePicking(@Valid @RequestBody CompletePickingRequest request) {
    return ResponseEntity.ok(toResponse(service.completePicking(request)));
  }

  @PostMapping("/pack")
  public ResponseEntity<FulfillmentResponse> pack(@Valid @RequestBody PackRequest request) {
    return ResponseEntity.ok(toResponse(service.pack(request)));
  }

  @PostMapping("/ship")
  public ResponseEntity<FulfillmentResponse> ship(@Valid @RequestBody ShipRequest request) {
    return ResponseEntity.ok(toResponse(service.ship(request)));
  }

  @GetMapping("/{orderId}")
  public ResponseEntity<FulfillmentResponse> get(@PathVariable String orderId) {
    return ResponseEntity.ok(toResponse(service.getByOrderId(orderId)));
  }

  private FulfillmentResponse toResponse(Fulfillment fulfillment) {
    var items = fulfillment.getItems().stream()
        .map(item -> new FulfillmentResponse.Item(item.getProductId(), item.getProductName(), item.getQuantity()))
        .toList();

    Optional<PackageEntity> latestPackage = fulfillment.getPackages().stream()
        .max(Comparator.comparing(PackageEntity::getId, Comparator.nullsLast(Long::compareTo)));

    FulfillmentResponse.Address address = new FulfillmentResponse.Address(
        fulfillment.getRecipientName(),
        fulfillment.getStreet(),
        fulfillment.getPostalCode(),
        fulfillment.getCity(),
        fulfillment.getCountry()
    );

    return new FulfillmentResponse(
        fulfillment.getOrderId(),
        fulfillment.getStatus(),
        items,
        latestPackage.map(PackageEntity::getTrackingNumber).orElse(null),
        latestPackage.map(PackageEntity::getCarrier).orElse(null),
        address,
        fulfillment.getCreatedAt(),
        fulfillment.getUpdatedAt()
    );
  }
}
