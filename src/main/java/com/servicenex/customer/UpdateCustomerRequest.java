package com.servicenex.customer;

import jakarta.validation.constraints.Email;

public record UpdateCustomerRequest(
        String firstName,
        String lastName,
        String phone,
        @Email String email,
        String address) {
}
