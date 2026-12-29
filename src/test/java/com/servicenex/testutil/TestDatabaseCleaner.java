package com.servicenex.testutil;

import com.servicenex.customer.CustomerRepository;
import com.servicenex.servicetype.ServiceTypeRepository;
import com.servicenex.workorder.WorkOrderRepository;
import com.servicenex.workorderhistory.WorkOrderHistoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDatabaseCleaner {
    private final WorkOrderHistoryRepository workOrderHistoryRepository;
    private final WorkOrderRepository workOrderRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public void clean() {
        workOrderHistoryRepository.deleteAll();
        workOrderRepository.deleteAll();
        serviceTypeRepository.deleteAll();
        customerRepository.deleteAll();
    }
}
