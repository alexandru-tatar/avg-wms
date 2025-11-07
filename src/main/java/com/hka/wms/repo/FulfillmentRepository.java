package com.hka.wms.repo;

import com.hka.wms.domain.Fulfillment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FulfillmentRepository extends JpaRepository<Fulfillment, Long> {
  Optional<Fulfillment> findByOrderId(String orderId);
  Optional<Fulfillment> findByIdempotencyKey(String idempotencyKey);
}
