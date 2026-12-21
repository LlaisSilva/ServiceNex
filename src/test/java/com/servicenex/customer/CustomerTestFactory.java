package com.servicenex.customer;

public  class CustomerTestFactory {
    public static Customer createCustomer() {
        return Customer.builder()
                .firstName("Joao")
                .lastName("Silva")
                .phone("551192200505")
                .email("joao@email.com")
                .address("Rua A")
                .build();
    }
}
