package com.servicenex.workorderhistory;


import com.servicenex.workorder.WorkOrder;
import com.servicenex.workorder.WorkOrderStatus;

public class WorkOrderHistoryTestFactory {

    public static WorkOrderHistory createWorkOrderHistory(
            WorkOrder workOrder,
            WorkOrderStatus oldStatus,
            WorkOrderStatus newStatus) {

        return WorkOrderHistory.builder()
                .workOrder(workOrder)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .description("Work order status changed")
                .build();
    }
}
