
package com.servicenex.workorder;



import com.servicenex.customer.Customer;
import com.servicenex.servicetype.ServiceType;
import com.servicenex.customer.CustomerRepository;
import com.servicenex.servicetype.ServiceTypeRepository;
import com.servicenex.workorderhistory.WorkOrderHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkOrderServiceTest {
    @Mock
    private WorkOrderHistoryRepository workOrderHistoryRepository;

    @Mock
    private WorkOrderRepository workOrderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ServiceTypeRepository serviceTypeRepository;

    @Mock
    private WorkOrderMapper workOrderMapper;

    @Mock
    private WorkOrderResponse response;

    @InjectMocks
    private WorkOrderService workOrderService;


    // CREATE

    @Test
    void shouldCreateWorkOrder_whenRequestIsValid() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        CreateWorkOrderRequest request =
                WorkOrderTestFactory.createRequest(1L, 1L);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        when(serviceType.isActive()).thenReturn(true);

        when(workOrderRepository.save(any(WorkOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(workOrderMapper.toResponse(any(WorkOrder.class)))
                .thenReturn(response);

        WorkOrderResponse result = workOrderService.create(request);

        assertThat(result).isSameAs(response);

        ArgumentCaptor<WorkOrder> captor =
                ArgumentCaptor.forClass(WorkOrder.class);

        verify(workOrderRepository).save(captor.capture());

        WorkOrder savedWorkOrder = captor.getValue();

        assertThat(savedWorkOrder.getCustomer()).isSameAs(customer);
        assertThat(savedWorkOrder.getServiceType()).isSameAs(serviceType);
        assertThat(savedWorkOrder.getDescription()).isEqualTo("Broken screen");
        assertThat(savedWorkOrder.getStatus()).isEqualTo(WorkOrderStatus.OPEN);
    }

    @Test
    void shouldThrowException_whenCustomerDoesNotExist() {
        CreateWorkOrderRequest request =
                WorkOrderTestFactory.createRequest(1L, 1L);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> workOrderService.create(request))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenServiceTypeDoesNotExist() {
        Customer customer = mock(Customer.class);

        CreateWorkOrderRequest request =
                WorkOrderTestFactory.createRequest(1L, 1L);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> workOrderService.create(request))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenServiceTypeIsInactive() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        CreateWorkOrderRequest request =
                WorkOrderTestFactory.createRequest(1L, 1L);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        when(serviceType.isActive()).thenReturn(false);

        assertThatThrownBy(() -> workOrderService.create(request))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderRepository, never()).save(any());
    }


    // FIND BY ID

    @Test
    void shouldReturnWorkOrder_whenIdExists() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        when(workOrderMapper.toResponse(workOrder))
                .thenReturn(response);

        WorkOrderResponse result = workOrderService.findById(1L);

        assertThat(result).isSameAs(response);

        verify(workOrderRepository).findById(1L);
    }

    @Test
    void shouldThrowException_whenWorkOrderDoesNotExist() {
        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> workOrderService.findById(1L))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderMapper, never()).toResponse(any());
    }


    // FIND ALL

    @Test
    void shouldReturnWorkOrders_whenWorkOrdersExist() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        when(workOrderRepository.findAll())
                .thenReturn(List.of(workOrder));

        when(workOrderMapper.toResponse(workOrder))
                .thenReturn(response);

        List<WorkOrderResponse> result = workOrderService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(response);
    }

    @Test
    void shouldReturnEmptyList_whenThereAreNoWorkOrders() {
        when(workOrderRepository.findAll())
                .thenReturn(List.of());

        List<WorkOrderResponse> result = workOrderService.findAll();

        assertThat(result).isEmpty();
    }


    // UPDATE

    @Test
    void shouldUpdateWorkOrderDescription_whenRequestIsValid() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        UpdateWorkOrderRequest request =
                WorkOrderTestFactory.createUpdateRequest();

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        when(workOrderRepository.save(workOrder))
                .thenReturn(workOrder);

        when(workOrderMapper.toResponse(workOrder))
                .thenReturn(response);

        WorkOrderResponse result = workOrderService.update(1L, request);

        assertThat(workOrder.getDescription())
                .isEqualTo("Screen and touch not working");

        assertThat(result).isSameAs(response);

        verify(workOrderRepository).save(workOrder);
    }

    @Test
    void shouldThrowException_whenUpdatingNonexistentWorkOrder() {
        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.empty());

        UpdateWorkOrderRequest request =
                WorkOrderTestFactory.createUpdateRequest();

        assertThatThrownBy(() -> workOrderService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenUpdatingWithInactiveServiceType() {
        Customer customer = mock(Customer.class);
        ServiceType currentServiceType = mock(ServiceType.class);
        ServiceType inactiveServiceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, currentServiceType);

        UpdateWorkOrderRequest request =
                new UpdateWorkOrderRequest(2L, null);

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        when(serviceTypeRepository.findById(2L))
                .thenReturn(Optional.of(inactiveServiceType));

        when(inactiveServiceType.isActive()).thenReturn(false);

        assertThatThrownBy(() -> workOrderService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenDescriptionIsBlank() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        UpdateWorkOrderRequest request =
                new UpdateWorkOrderRequest(null, "   ");

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        assertThatThrownBy(() -> workOrderService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderRepository, never()).save(any());
    }


    // UPDATE STATUS

    @Test
    void shouldUpdateStatusToInProgress_whenCurrentStatusIsOpen() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        UpdateWorkOrderStatusRequest request =
                WorkOrderTestFactory.createStatusRequest(
                        WorkOrderStatus.IN_PROGRESS
                );

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        when(workOrderRepository.save(workOrder))
                .thenReturn(workOrder);

        when(workOrderMapper.toResponse(workOrder))
                .thenReturn(response);

        WorkOrderResponse result =
                workOrderService.updateStatus(1L, request);

        assertThat(workOrder.getStatus())
                .isEqualTo(WorkOrderStatus.IN_PROGRESS);

        assertThat(result).isSameAs(response);

        verify(workOrderRepository).save(workOrder);
    }

    @Test
    void shouldUpdateStatusToWaitingForParts_whenCurrentStatusIsInProgress() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        workOrder.updateStatus(WorkOrderStatus.IN_PROGRESS);

        UpdateWorkOrderStatusRequest request =
                WorkOrderTestFactory.createStatusRequest(
                        WorkOrderStatus.WAITING_FOR_PARTS
                );

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        when(workOrderRepository.save(workOrder))
                .thenReturn(workOrder);

        when(workOrderMapper.toResponse(workOrder))
                .thenReturn(response);

        workOrderService.updateStatus(1L, request);

        assertThat(workOrder.getStatus())
                .isEqualTo(WorkOrderStatus.WAITING_FOR_PARTS);

        verify(workOrderRepository).save(workOrder);
    }

    @Test
    void shouldThrowException_whenStatusTransitionIsInvalid() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        UpdateWorkOrderStatusRequest request =
                WorkOrderTestFactory.createStatusRequest(
                        WorkOrderStatus.COMPLETED
                );

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        assertThatThrownBy(() ->
                workOrderService.updateStatus(1L, request))
                .isInstanceOf(ResponseStatusException.class);

        assertThat(workOrder.getStatus())
                .isEqualTo(WorkOrderStatus.OPEN);

        verify(workOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenUpdatingStatusOfCompletedWorkOrder() {
        Customer customer = mock(Customer.class);
        ServiceType serviceType = mock(ServiceType.class);

        WorkOrder workOrder =
                WorkOrderTestFactory.createWorkOrder(customer, serviceType);

        workOrder.updateStatus(WorkOrderStatus.COMPLETED);

        UpdateWorkOrderStatusRequest request =
                WorkOrderTestFactory.createStatusRequest(
                        WorkOrderStatus.IN_PROGRESS
                );

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.of(workOrder));

        assertThatThrownBy(() ->
                workOrderService.updateStatus(1L, request))
                .isInstanceOf(ResponseStatusException.class);

        assertThat(workOrder.getStatus())
                .isEqualTo(WorkOrderStatus.COMPLETED);

        verify(workOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenUpdatingStatusOfNonexistentWorkOrder() {
        UpdateWorkOrderStatusRequest request =
                WorkOrderTestFactory.createStatusRequest(
                        WorkOrderStatus.IN_PROGRESS
                );

        when(workOrderRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                workOrderService.updateStatus(1L, request))
                .isInstanceOf(ResponseStatusException.class);

        verify(workOrderRepository, never()).save(any());
    }
}
