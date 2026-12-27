package com.servicenex.workorder;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WorkOrderMapper {

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "serviceTypeId", source = "serviceType.id")
    WorkOrderResponse toResponse(WorkOrder workOrder);
}
