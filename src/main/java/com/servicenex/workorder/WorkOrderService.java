package com.servicenex.workorder;

import com.servicenex.customer.Customer;
import com.servicenex.customer.CustomerRepository;
import com.servicenex.servicetype.ServiceType;
import com.servicenex.servicetype.ServiceTypeRepository;
import com.servicenex.workorderhistory.WorkOrderHistory;
import com.servicenex.workorderhistory.WorkOrderHistoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.sql.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkOrderService {
    private final WorkOrderRepository workOrderRepository;
    private final CustomerRepository customerRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderHistoryRepository workOrderHistoryRepository;


    @Transactional
    public WorkOrderResponse create(CreateWorkOrderRequest request){
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Client id not found"
        ));

        ServiceType serviceType = serviceTypeRepository.findById(request.serviceTypeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service type id not found"
                ));

        if(!serviceType.isActive()){
            throw  new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Service type is inactive"
            );

        }        WorkOrder workOrder = WorkOrder.builder()
                .customer(customer)
                .serviceType(serviceType)
                .description(request.description())
                .build();

        WorkOrder savedWorkOrder = workOrderRepository.save(workOrder);

        WorkOrderHistory history = WorkOrderHistory.builder()
                .workOrder(savedWorkOrder)
                .oldStatus(null)
                .newStatus(WorkOrderStatus.OPEN)
                .description("Work order create")
                .build();


        workOrderHistoryRepository.save(history);

        return workOrderMapper.toResponse(savedWorkOrder);
    }

    public WorkOrderResponse findById(Long id){
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Work order id not found"));
        return workOrderMapper.toResponse(workOrder);
    }

    public List<WorkOrderResponse> findAll(){
        return workOrderRepository.findAll()
                .stream()
                .map(workOrderMapper::toResponse)
                .toList();

    }

    public WorkOrderResponse update(Long id, UpdateWorkOrderRequest request){
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Work order id not found"
                ));
        ServiceType serviceType = null;

        if (request.serviceTypeId() != null) {
            serviceType = serviceTypeRepository.findById(request.serviceTypeId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Service type id not found"
                    ));
            if (!serviceType.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Service type is inactive"
                );
            }


        }
        if (request.description() != null &&
                !StringUtils.hasText(request.description())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Description cannot be blank"
            );
        }
        workOrder.update(serviceType, request.description());

        WorkOrder updatedWorkOrder = workOrderRepository.save(workOrder);

        return workOrderMapper.toResponse(updatedWorkOrder);
    }

    @Transactional
    public WorkOrderResponse updateStatus(Long id, UpdateWorkOrderStatusRequest request){
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Work order id not found"
                ));

        WorkOrderStatus currentStatus = workOrder.getStatus();
        WorkOrderStatus newStatus = request.status();

        boolean validTransition = switch(currentStatus){
            case OPEN ->
                    newStatus == WorkOrderStatus.IN_PROGRESS ||
                    newStatus == WorkOrderStatus.CANCELLED;

            case IN_PROGRESS ->
                    newStatus == WorkOrderStatus.WAITING_FOR_PARTS ||
                    newStatus == WorkOrderStatus.COMPLETED ||
                    newStatus == WorkOrderStatus.CANCELLED;

            case WAITING_FOR_PARTS ->
                    newStatus == WorkOrderStatus.IN_PROGRESS ||
                    newStatus == WorkOrderStatus.CANCELLED;

            case COMPLETED, CANCELLED -> false;
        };

        if(!validTransition){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid work order status transition"
            );

        }

        workOrder.updateStatus(newStatus);

        WorkOrder updatedWorkOrder = workOrderRepository.save(workOrder);

        WorkOrderHistory history = WorkOrderHistory
                .builder()
                .workOrder(updatedWorkOrder)
                .oldStatus(currentStatus)
                .newStatus(newStatus)
                .description("Work order status changed")
                .build();

        workOrderHistoryRepository.save(history);

        return workOrderMapper.toResponse(updatedWorkOrder);
    }



}
