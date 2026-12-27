package com.servicenex.workorder;


public record UpdateWorkOrderRequest(
         Long serviceTypeId,
        String description
        ) {
}
