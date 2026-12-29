
package com.servicenex.workorder;

import com.servicenex.TestContainersConfiguration;
import com.servicenex.customer.Customer;
import com.servicenex.customer.CustomerRepository;
import com.servicenex.customer.CustomerTestFactory;

import com.servicenex.servicetype.ServiceType;
import com.servicenex.servicetype.ServiceTypeRepository;
import com.servicenex.servicetype.ServiceTypeTestFactory;


import com.servicenex.testutil.TestDatabaseCleaner;
import com.servicenex.workorderhistory.WorkOrderHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestContainersConfiguration.class)
@AutoConfigureMockMvc
public class WorkOrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WorkOrderHistoryRepository workOrderHistoryRepository;


    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ServiceTypeRepository serviceTypeRepository;
    @Autowired
    private TestDatabaseCleaner testDatabaseCleaner;


    @BeforeEach
    void setUp() {
        testDatabaseCleaner.clean();
    }


    // -------------------------
    // Helper methods
    // -------------------------

    private Customer saveCustomer() {
        return customerRepository.save(
                CustomerTestFactory.createCustomer()
        );
    }

    private ServiceType saveServiceType() {
        return serviceTypeRepository.save(
                ServiceTypeTestFactory.createServiceType()
        );
    }

    private ServiceType saveInactiveServiceType() {

        ServiceType serviceType =
                ServiceTypeTestFactory.createServiceType();

        serviceType.update(null, null, false);

        return serviceTypeRepository.save(serviceType);
    }

    private WorkOrder saveWorkOrder() {

        Customer customer = saveCustomer();

        ServiceType serviceType = saveServiceType();

        return workOrderRepository.save(
                WorkOrderTestFactory.createWorkOrder(
                        customer,
                        serviceType
                )
        );
    }


    // -------------------------
    // CREATE
    // -------------------------

    @Test
    void shouldCreateWorkOrder_whenRequestIsValid() throws Exception {

        Customer customer = saveCustomer();

        ServiceType serviceType = saveServiceType();

        String json = """
                {
                    "customerId": %d,
                    "serviceTypeId": %d,
                    "description": "Broken screen"
                }
                """.formatted(customer.getId(), serviceType.getId());

        mockMvc.perform(post("/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.customerId").value(customer.getId()))
                .andExpect(jsonPath("$.serviceTypeId").value(serviceType.getId()))
                .andExpect(jsonPath("$.description").value("Broken screen"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void shouldReturnNotFound_whenCustomerDoesNotExist() throws Exception {

        ServiceType serviceType = saveServiceType();

        String json = """
                {
                    "customerId": 99999,
                    "serviceTypeId": %d,
                    "description": "Broken screen"
                }
                """.formatted(serviceType.getId());

        mockMvc.perform(post("/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFound_whenServiceTypeDoesNotExist() throws Exception {

        Customer customer = saveCustomer();

        String json = """
                {
                    "customerId": %d,
                    "serviceTypeId": 99999,
                    "description": "Broken screen"
                }
                """.formatted(customer.getId());

        mockMvc.perform(post("/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequest_whenServiceTypeIsInactive() throws Exception {

        Customer customer = saveCustomer();

        ServiceType serviceType = saveInactiveServiceType();

        String json = """
                {
                    "customerId": %d,
                    "serviceTypeId": %d,
                    "description": "Broken screen"
                }
                """.formatted(customer.getId(), serviceType.getId());

        mockMvc.perform(post("/work-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }


    // -------------------------
    // FIND BY ID
    // -------------------------

    @Test
    void shouldReturnWorkOrder_whenIdExists() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        mockMvc.perform(get("/work-orders/{id}", workOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(workOrder.getId()))
                .andExpect(jsonPath("$.description").value("Broken screen"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void shouldReturnNotFound_whenWorkOrderDoesNotExist() throws Exception {

        mockMvc.perform(get("/work-orders/{id}", 99999))
                .andExpect(status().isNotFound());
    }


    // -------------------------
    // FIND ALL
    // -------------------------

    @Test
    void shouldReturnAllWorkOrders_whenWorkOrdersExist() throws Exception {

        Customer customer = saveCustomer();

        ServiceType serviceType = saveServiceType();

        workOrderRepository.save(
                WorkOrderTestFactory.createWorkOrder(customer, serviceType)
        );

        workOrderRepository.save(
                WorkOrderTestFactory.createWorkOrder(customer, serviceType)
        );

        mockMvc.perform(get("/work-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnEmptyList_whenNoWorkOrdersExist() throws Exception {

        mockMvc.perform(get("/work-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }


    // -------------------------
    // UPDATE
    // -------------------------

    @Test
    void shouldUpdateDescription_whenRequestIsValid() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        String json = """
                {
                    "description": "Screen and touch not working"
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description")
                        .value("Screen and touch not working"));
    }

    @Test
    void shouldUpdateServiceType_whenServiceTypeIsActive() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        ServiceType newServiceType = serviceTypeRepository.save(
                ServiceType.builder()
                        .name("Battery replacement")
                        .description("Battery repair and replacement")
                        .build()
        );

        String json = """
                {
                    "serviceTypeId": %d
                }
                """.formatted(newServiceType.getId());

        mockMvc.perform(patch("/work-orders/{id}", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceTypeId")
                        .value(newServiceType.getId()));
    }

    @Test
    void shouldKeepExistingValues_whenFieldsAreNull() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        String json = """
                {}
                """;

        mockMvc.perform(patch("/work-orders/{id}", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Broken screen"))
                .andExpect(jsonPath("$.serviceTypeId")
                        .value(workOrder.getServiceType().getId()));
    }

    @Test
    void shouldReturnBadRequest_whenDescriptionIsBlank() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        String json = """
                {
                    "description": "   "
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }


    // -------------------------
    // UPDATE STATUS
    // -------------------------

    @Test
    void shouldUpdateStatus_whenTransitionIsValid() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        String json = """
                {
                    "status": "IN_PROGRESS"
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}/status", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void shouldUpdateStatusToWaitingForParts_whenWorkOrderIsInProgress()
            throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        workOrder.updateStatus(WorkOrderStatus.IN_PROGRESS);

        workOrderRepository.save(workOrder);

        String json = """
                {
                    "status": "WAITING_FOR_PARTS"
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}/status", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING_FOR_PARTS"));
    }

    @Test
    void shouldReturnBadRequest_whenTransitionIsInvalid() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        String json = """
                {
                    "status": "COMPLETED"
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}/status", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequest_whenTryingToReopenCompletedWorkOrder()
            throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        workOrder.updateStatus(WorkOrderStatus.COMPLETED);

        workOrderRepository.save(workOrder);

        String json = """
                {
                    "status": "IN_PROGRESS"
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}/status", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldCancelWorkOrder_whenTransitionIsValid() throws Exception {

        WorkOrder workOrder = saveWorkOrder();

        String json = """
                {
                    "status": "CANCELLED"
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}/status", workOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldReturnNotFound_whenUpdatingStatusOfNonexistentWorkOrder()
            throws Exception {

        String json = """
                {
                    "status": "IN_PROGRESS"
                }
                """;

        mockMvc.perform(patch("/work-orders/{id}/status", 99999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }
}