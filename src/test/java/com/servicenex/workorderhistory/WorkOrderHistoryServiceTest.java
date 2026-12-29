package com.servicenex.workorderhistory;


import com.servicenex.workorder.WorkOrder;
import com.servicenex.workorder.WorkOrderStatus;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkOrderHistoryServiceTest {

    @Mock
    private WorkOrderHistoryRepository workOrderHistoryRepository;

    @Mock
    private WorkOrderHistoryMapper workOrderHistoryMapper;

    @InjectMocks
    private WorkOrderHistoryService workOrderHistoryService;

    @Test
    void shouldReturnWorkOrderHistory_whenHistoryExists() {


        Long workOrderId = 1L;

        WorkOrder workOrder = mock(WorkOrder.class);

        WorkOrderHistory history =
                WorkOrderHistoryTestFactory.createWorkOrderHistory(
                        workOrder,
                        null,
                        WorkOrderStatus.OPEN
                );

        List<WorkOrderHistory> histories = List.of(history);

        WorkOrderHistoryResponse response =
                new WorkOrderHistoryResponse(
                        1L,
                        workOrderId,
                        null,
                        WorkOrderStatus.OPEN,
                        null,
                        "Work order created"
                );

        List<WorkOrderHistoryResponse> responses = List.of(response);

        when(workOrderHistoryRepository
                .findByWorkOrder_IdOrderByChangedAtDesc(workOrderId))
                .thenReturn(histories);

        when(workOrderHistoryMapper.toResponseList(histories))
                .thenReturn(responses);


        List<WorkOrderHistoryResponse> result =
                workOrderHistoryService.findByWorkOrderId(workOrderId);

        assertEquals(responses, result);

        verify(workOrderHistoryRepository)
                .findByWorkOrder_IdOrderByChangedAtDesc(workOrderId);

        verify(workOrderHistoryMapper).toResponseList(histories);
    }

    @Test
    void shouldReturnEmptyList_whenHistoryDoesNotExist() {


        Long workOrderId = 1L;

        List<WorkOrderHistory> histories = List.of();
        List<WorkOrderHistoryResponse> responses = List.of();

        when(workOrderHistoryRepository
                .findByWorkOrder_IdOrderByChangedAtDesc(workOrderId))
                .thenReturn(histories);

        when(workOrderHistoryMapper.toResponseList(histories))
                .thenReturn(responses);


        List<WorkOrderHistoryResponse> result =
                workOrderHistoryService.findByWorkOrderId(workOrderId);


        assertEquals(responses, result);

        verify(workOrderHistoryRepository)
                .findByWorkOrder_IdOrderByChangedAtDesc(workOrderId);

        verify(workOrderHistoryMapper).toResponseList(histories);
    }
}