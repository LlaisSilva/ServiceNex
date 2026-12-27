package com.servicenex.workorder;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @PostMapping
    public ResponseEntity<WorkOrderResponse> create(
            @Valid @RequestBody CreateWorkOrderRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workOrderService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrderResponse> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(workOrderService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<WorkOrderResponse>> findAll() {

        return ResponseEntity.ok(workOrderService.findAll());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<WorkOrderResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWorkOrderRequest request) {

        return ResponseEntity.ok(workOrderService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<WorkOrderResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWorkOrderStatusRequest request) {

        return ResponseEntity.ok(workOrderService.updateStatus(id, request));
    }
}