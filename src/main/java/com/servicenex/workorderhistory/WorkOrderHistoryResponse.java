package com.servicenex.workorderhistory;

import com.servicenex.workorder.WorkOrderStatus;

import java.time.LocalDateTime;

public record WorkOrderHistoryResponse(
        Long id,
        Long workOrderId,
        WorkOrderStatus oldStatus,
        WorkOrderStatus newStatus,
        LocalDateTime changedAt,
        String description
) {
}
