package com.hka.wms.service;

import com.hka.wms.api.dto.*;
import com.hka.wms.domain.*;
import com.hka.wms.repo.FulfillmentRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

@Service
public class FulfillmentService {

  private static final Logger log = LoggerFactory.getLogger(FulfillmentService.class);

  private final FulfillmentRepository fulfillmentRepository;

  public FulfillmentService(FulfillmentRepository fulfillmentRepository) {
    this.fulfillmentRepository = fulfillmentRepository;
  }

  @Transactional
  public Fulfillment createFulfillment(CreateFulfillmentRequest request, String idempotencyKey) {
    log.info("Create fulfillment orderId={} idemKey={}", request.orderId(), idempotencyKey);
    return firstMatch(idempotencyKey, fulfillmentRepository::findByIdempotencyKey)
        .or(() -> fulfillmentRepository.findByOrderId(request.orderId()))
        .orElseGet(() -> fulfillmentRepository.save(newFulfillment(request, idempotencyKey)));
  }

  @Transactional
  public Fulfillment startPicking(StartPickingRequest request) {
    log.info("Start picking orderId={} assignee={}", request.orderId(), request.assignee());
    Fulfillment fulfillment = getByOrderIdOrThrow(request.orderId());
    requireStatus(fulfillment, FulfillmentStatus.FULFILLMENT_CREATED);

    fulfillment.setStatus(FulfillmentStatus.PICKING);
    fulfillment.getPickTasks().stream()
        .filter(task -> task.getStatus() == PickTaskStatus.OPEN)
        .forEach(task -> {
          task.setStatus(PickTaskStatus.IN_PROGRESS);
          task.setAssignee(request.assignee());
        });
    return fulfillment;
  }

  @Transactional
  public Fulfillment completePicking(CompletePickingRequest request) {
    log.info("Complete picking orderId={}", request.orderId());
    Fulfillment fulfillment = getByOrderIdOrThrow(request.orderId());
    requireStatus(fulfillment, FulfillmentStatus.PICKING);

    fulfillment.getPickTasks().forEach(task -> task.setStatus(PickTaskStatus.DONE));
    fulfillment.setStatus(FulfillmentStatus.PICKED);
    return fulfillment;
  }

  @Transactional
  public Fulfillment pack(PackRequest request) {
    log.info("Pack orderId={} weight={} dimensions={}", request.orderId(), request.weightKg(), request.dimensions());
    Fulfillment fulfillment = getByOrderIdOrThrow(request.orderId());
    requireStatus(fulfillment, FulfillmentStatus.PICKED);

    PackageEntity pkg = fulfillment.getPackages().stream()
        .findFirst()
        .orElseGet(() -> {
          PackageEntity created = new PackageEntity();
          created.setStatus(PackageStatus.OPEN);
          fulfillment.addPackage(created);
          return created;
        });

    pkg.setStatus(PackageStatus.SEALED);
    pkg.setWeightKg(request.weightKg());
    pkg.setDimensions(request.dimensions());
    fulfillment.setStatus(FulfillmentStatus.PACKED);
    return fulfillment;
  }

  @Transactional
  public Fulfillment ship(ShipRequest request) {
    log.info("Ship orderId={} carrier={}", request.orderId(), request.carrier());
    Fulfillment fulfillment = getByOrderIdOrThrow(request.orderId());
    requireStatus(fulfillment, FulfillmentStatus.PACKED);

    PackageEntity pkg = fulfillment.getPackages().stream()
        .max(Comparator.comparing(PackageEntity::getId, Comparator.nullsLast(Long::compareTo)))
        .orElseThrow(() -> new IllegalStateException("package missing for orderId=" + request.orderId()));

    pkg.setTrackingNumber(generateTracking(fulfillment.getOrderId()));
    pkg.setCarrier(request.carrier());
    pkg.setStatus(PackageStatus.SEALED);

    fulfillment.setStatus(FulfillmentStatus.SHIPPED);
    return fulfillment;
  }

  @Transactional
  public Fulfillment cancel(String orderId) {
    Fulfillment fulfillment = getByOrderIdOrThrow(orderId);
    fulfillment.setStatus(FulfillmentStatus.CANCELLED);
    fulfillment.getPickTasks().forEach(task -> task.setStatus(PickTaskStatus.CANCELLED));
    return fulfillment;
  }

  @Transactional(Transactional.TxType.SUPPORTS)
  public Fulfillment getByOrderId(String orderId) {
    return getByOrderIdOrThrow(orderId);
  }

  private Fulfillment newFulfillment(CreateFulfillmentRequest request, String idempotencyKey) {
    Fulfillment fulfillment = new Fulfillment();
    fulfillment.setOrderId(request.orderId());
    fulfillment.setStatus(FulfillmentStatus.FULFILLMENT_CREATED);
    fulfillment.setIdempotencyKey(idempotencyKey);
    CreateFulfillmentRequest.Address address = request.address();
    fulfillment.setRecipientName(address.recipientName());
    fulfillment.setStreet(address.street());
    fulfillment.setPostalCode(address.postalCode());
    fulfillment.setCity(address.city());
    fulfillment.setCountry(address.country());

    request.items().stream()
        .map(this::toItemEntity)
        .forEach(fulfillment::addItem);

    PickTask initialTask = new PickTask();
    initialTask.setStatus(PickTaskStatus.OPEN);
    fulfillment.addPickTask(initialTask);

    return fulfillment;
  }

  private FulfillmentItem toItemEntity(CreateFulfillmentRequest.Item item) {
    FulfillmentItem entity = new FulfillmentItem();
    entity.setProductId(item.productId());
    entity.setProductName(item.productName());
    entity.setQuantity(item.quantity());
    return entity;
  }

  private Fulfillment getByOrderIdOrThrow(String orderId) {
    return fulfillmentRepository.findByOrderId(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Fulfillment not found for orderId=" + orderId));
  }

  private void requireStatus(Fulfillment fulfillment, FulfillmentStatus expected) {
    if (fulfillment.getStatus() != expected) {
      throw new IllegalStateException("Fulfillment in state " + fulfillment.getStatus() + ", expected " + expected);
    }
  }

  private String generateTracking(String orderId) {
    return "TRK-" + orderId + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
  }

  private static <T> Optional<T> firstMatch(String key, java.util.function.Function<String, Optional<T>> finder) {
    return Optional.ofNullable(key).flatMap(finder);
  }
}
