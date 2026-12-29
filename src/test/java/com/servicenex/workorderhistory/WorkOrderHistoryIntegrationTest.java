package com.servicenex.workorderhistory;

import com.servicenex.TestContainersConfiguration;
import com.servicenex.customer.Customer;
import com.servicenex.customer.CustomerRepository;
import com.servicenex.customer.CustomerTestFactory;
import com.servicenex.servicetype.ServiceType;
import com.servicenex.servicetype.ServiceTypeRepository;
import com.servicenex.servicetype.ServiceTypeTestFactory;
import com.servicenex.testutil.TestDatabaseCleaner;
import com.servicenex.workorder.WorkOrder;
import com.servicenex.workorder.WorkOrderRepository;
import com.servicenex.workorder.WorkOrderStatus;
import com.servicenex.workorder.WorkOrderTestFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@ActiveProfiles("test")
@Import(TestContainersConfiguration.class)
@AutoConfigureMockMvc
public class WorkOrderHistoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ServiceTypeRepository serviceTypeRepository;

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Autowired
    private WorkOrderHistoryRepository workOrderHistoryRepository;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @BeforeEach
    void setUp() {
        databaseCleaner.clean();
    }

    private WorkOrder saveWorkOrder() {
        Customer customer = customerRepository.save(
                CustomerTestFactory.createCustomer()
        );

        ServiceType serviceType = serviceTypeRepository.save(
                ServiceTypeTestFactory.createServiceType()
        );

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        return workOrderRepository.save(workOrder);
    }

    @Test
    void shouldReturnWorkOrderHistory_whenHistoryExists() throws Exception {
        WorkOrder workOrder = saveWorkOrder();

        WorkOrderHistory history =
                WorkOrderHistoryTestFactory.createWorkOrderHistory(
                        workOrder,
                        null,
                        WorkOrderStatus.OPEN
                );

        workOrderHistoryRepository.save(history);

        mockMvc.perform(get("/work-orders/{workOrderId}/history", workOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].workOrderId").value(workOrder.getId()))
                .andExpect(jsonPath("$[0].oldStatus").doesNotExist())
                .andExpect(jsonPath("$[0].newStatus").value("OPEN"))
                .andExpect(jsonPath("$[0].changedAt").exists());
    }

    @Test
    void shouldReturnEmptyList_whenWorkOrderHasNoHistory() throws Exception {
        WorkOrder workOrder = saveWorkOrder();

        mockMvc.perform(get("/work-orders/{workOrderId}/history", workOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
