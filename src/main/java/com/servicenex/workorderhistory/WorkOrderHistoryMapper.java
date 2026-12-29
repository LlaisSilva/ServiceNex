package com.servicenex.workorderhistory;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WorkOrderHistoryMapper {
    @Mapping(target = "workOrderId", source = "workOrder.id")
    WorkOrderHistoryResponse toResponse(WorkOrderHistory workOrderHistory);


    List<WorkOrderHistoryResponse> toResponseList(
            List<WorkOrderHistory> workOrderHistories
    );
}
