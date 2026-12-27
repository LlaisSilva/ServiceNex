package com.servicenex.workorder;

import com.servicenex.customer.Customer;
import com.servicenex.servicetype.ServiceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;



public record CreateWorkOrderRequest(
        @NotNull Long customerId,
        @NotNull Long serviceTypeId,
        @NotBlank String description

) {
}
