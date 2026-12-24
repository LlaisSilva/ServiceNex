package com.servicenex.customer;

public record CustomerResponse(Long id, String firstName, String lastName, String phone, String email, String address) {
}
