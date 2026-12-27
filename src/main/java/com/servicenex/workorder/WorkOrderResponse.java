package com.servicenex.workorder;

import com.servicenex.customer.Customer;
import com.servicenex.servicetype.ServiceType;

import java.time.LocalDateTime;

public record WorkOrderResponse(
        Long id,
        Long customerId,
        String customerName,
        Long serviceTypeId,
        String serviceTypeName,
        String description,
        WorkOrderStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
