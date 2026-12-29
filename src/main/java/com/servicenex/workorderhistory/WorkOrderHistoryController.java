package com.servicenex.workorderhistory;

import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/work-orders")
@RequiredArgsConstructor
public class WorkOrderHistoryController {

    private final WorkOrderHistoryService workOrderHistoryService;

    @GetMapping("/{workOrderId}/history")
    public ResponseEntity<List<WorkOrderHistoryResponse>> getWorkOrderHistory(@PathVariable Long workOrderId){
        return ResponseEntity.ok(workOrderHistoryService.findByWorkOrderId(workOrderId));

    }
}
