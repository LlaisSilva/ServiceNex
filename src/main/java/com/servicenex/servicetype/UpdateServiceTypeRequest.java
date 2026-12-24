package com.servicenex.servicetype;



public record UpdateServiceTypeRequest(
        String name,
         String description,
        Boolean active) {
}
