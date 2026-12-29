package com.servicenex.workorderhistory;


import com.servicenex.workorder.WorkOrderMapper;
import com.servicenex.workorder.WorkOrderRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkOrderHistoryService {

    private final WorkOrderHistoryRepository workOrderHistoryRepository;
    private final WorkOrderHistoryMapper workOrderHistoryMapper;

    public List<WorkOrderHistoryResponse> findByWorkOrderId(Long workOrderId){
        List<WorkOrderHistory> histories =
                workOrderHistoryRepository.findByWorkOrder_IdOrderByChangedAtDesc(workOrderId);
        return workOrderHistoryMapper.toResponseList(histories);
    }
}
