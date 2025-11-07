package com.hka.wms.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "pick_tasks")
public class PickTask {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private PickTaskStatus status;

  private String assignee;
  private String locationCode;
  private String notes;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "fulfillment_id", nullable = false)
  private Fulfillment fulfillment;

  public PickTask() {}

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public PickTaskStatus getStatus() {
    return status;
  }

  public void setStatus(PickTaskStatus status) {
    this.status = status;
  }

  public String getAssignee() {
    return assignee;
  }

  public void setAssignee(String assignee) {
    this.assignee = assignee;
  }

  public String getLocationCode() {
    return locationCode;
  }

  public void setLocationCode(String locationCode) {
    this.locationCode = locationCode;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String notes) {
    this.notes = notes;
  }

  public Fulfillment getFulfillment() {
    return fulfillment;
  }

  public void setFulfillment(Fulfillment fulfillment) {
    this.fulfillment = fulfillment;
  }
}
