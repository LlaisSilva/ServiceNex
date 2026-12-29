package com.servicenex.workorderhistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkOrderHistoryRepository extends JpaRepository<WorkOrderHistory, Long> {
    List<WorkOrderHistory> findByWorkOrder_IdOrderByChangedAtDesc(Long workOrderId);
}
