package com.servicenex.workorderhistory;

import com.servicenex.workorder.WorkOrder;
import com.servicenex.workorder.WorkOrderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkOrderHistory {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="work_order_id", nullable = false)
    @NotNull
    private WorkOrder workOrder;

    @Enumerated(EnumType.STRING)
    private WorkOrderStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkOrderStatus newStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime changedAt;

    @NotBlank
    @Column(nullable = false)
    private String description;

    @Builder
    public WorkOrderHistory(WorkOrder workOrder,
                            WorkOrderStatus oldStatus,
                            WorkOrderStatus newStatus,
                            String description) {
        this.workOrder = workOrder;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.description = description;
    }

    @PrePersist
    public void prePersist(){
        this.changedAt = LocalDateTime.now();
    }
}
