package com.servicenex.workorder;

import com.servicenex.customer.Customer;
import com.servicenex.servicetype.ServiceType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class WorkOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="customer_id", nullable = false)
    @NotNull
    private Customer customer;
    @ManyToOne
    @JoinColumn(name="service_type_id", nullable = false)
    @NotNull
    private ServiceType serviceType;

    @NotBlank
    @Column(nullable = false)
    private String description ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkOrderStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime  createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist(){
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }
    @PreUpdate
    public void preUpdate(){
        this.updatedAt = LocalDateTime.now();
    }

    @Builder

    public WorkOrder(Customer customer, ServiceType serviceType, String description, WorkOrderStatus status) {
        this.customer = customer;
        this.serviceType = serviceType;
        this.description = description;
        this.status = WorkOrderStatus.OPEN;
    }

    public void update(ServiceType serviceType, String description) {
        if (serviceType != null) {
            this.serviceType = serviceType;
        }

        if (description != null) {
            this.description = description;
        }
    }
    public void updateStatus(WorkOrderStatus status) {
        this.status = status;
    }
}
