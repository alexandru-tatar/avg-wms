package com.hka.wms.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fulfillments", uniqueConstraints = {
    @UniqueConstraint(name = "uk_fulfillment_order", columnNames = "order_id")
})
public class Fulfillment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "order_id", nullable = false, unique = true)
  private String orderId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private FulfillmentStatus status;

  @Column(nullable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  @Column(name = "idempotency_key", unique = true)
  private String idempotencyKey;

  @Column(nullable = false)
  private String recipientName;

  @Column(nullable = false)
  private String street;

  @Column(nullable = false)
  private String postalCode;

  @Column(nullable = false)
  private String city;

  @Column(nullable = false)
  private String country;

  @OneToMany(mappedBy = "fulfillment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  private List<FulfillmentItem> items = new ArrayList<>();

  @OneToMany(mappedBy = "fulfillment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  private List<PickTask> pickTasks = new ArrayList<>();

  @OneToMany(mappedBy = "fulfillment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  private List<PackageEntity> packages = new ArrayList<>();

  public Fulfillment() {}

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getOrderId() {
    return orderId;
  }

  public void setOrderId(String orderId) {
    this.orderId = orderId;
  }

  public FulfillmentStatus getStatus() {
    return status;
  }

  public void setStatus(FulfillmentStatus status) {
    this.status = status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }

  public String getIdempotencyKey() {
    return idempotencyKey;
  }

  public void setIdempotencyKey(String idempotencyKey) {
    this.idempotencyKey = idempotencyKey;
  }

  public String getRecipientName() {
    return recipientName;
  }

  public void setRecipientName(String recipientName) {
    this.recipientName = recipientName;
  }

  public String getStreet() {
    return street;
  }

  public void setStreet(String street) {
    this.street = street;
  }

  public String getPostalCode() {
    return postalCode;
  }

  public void setPostalCode(String postalCode) {
    this.postalCode = postalCode;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public String getCountry() {
    return country;
  }

  public void setCountry(String country) {
    this.country = country;
  }

  public List<FulfillmentItem> getItems() {
    return items;
  }

  public void setItems(List<FulfillmentItem> items) {
    this.items = items;
  }

  public List<PickTask> getPickTasks() {
    return pickTasks;
  }

  public void setPickTasks(List<PickTask> pickTasks) {
    this.pickTasks = pickTasks;
  }

  public List<PackageEntity> getPackages() {
    return packages;
  }

  public void setPackages(List<PackageEntity> packages) {
    this.packages = packages;
  }

  public void addItem(FulfillmentItem item) {
    items.add(item);
    item.setFulfillment(this);
  }

  public void addPickTask(PickTask pickTask) {
    pickTasks.add(pickTask);
    pickTask.setFulfillment(this);
  }

  public void addPackage(PackageEntity pkg) {
    packages.add(pkg);
    pkg.setFulfillment(this);
  }

  @PrePersist
  public void prePersist() {
    createdAt = Instant.now();
    updatedAt = createdAt;
  }

  @PreUpdate
  public void preUpdate() {
    updatedAt = Instant.now();
  }
}
