package com.servicenex.workorder;

import com.servicenex.customer.Customer;
import com.servicenex.servicetype.ServiceType;


public class WorkOrderTestFactory {

    public static WorkOrder createWorkOrder(
            Customer customer,
            ServiceType serviceType) {

        return WorkOrder.builder()
                .customer(customer)
                .serviceType(serviceType)
                .description("Broken screen")
                .build();
    }

    public static CreateWorkOrderRequest createRequest(
            Long customerId,
            Long serviceTypeId) {

        return new CreateWorkOrderRequest(
                customerId,
                serviceTypeId,
                "Broken screen"
        );
    }

    public static UpdateWorkOrderRequest createUpdateRequest() {

        return new UpdateWorkOrderRequest(
                null,
                "Screen and touch not working"
        );
    }

    public static UpdateWorkOrderStatusRequest createStatusRequest(
            WorkOrderStatus status) {

        return new UpdateWorkOrderStatusRequest(status);
    }
}