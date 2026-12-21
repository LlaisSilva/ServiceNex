package com.servicenex.customer;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerResponse create(CreateCustomerRequest request) {

        if (customerRepository.existsByPhone(request.phone())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Telefone ja cadastrado"
            );
        }

        if (hasText(request.email())
                && customerRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email ja cadastrado"
            );
        }

        Customer customer = Customer.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .email(normalizeEmail(request.email()))
                .address(request.address())
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(savedCustomer);
    }

    public CustomerResponse findById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client id not found"
                ));

        return customerMapper.toResponse(customer);
    }

    public List<CustomerResponse> findAll() {

        return customerRepository.findAll()
                .stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    public CustomerResponse update(Long id, UpdateCustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client id not found"
                ));

        if (request.phone() != null
                && !request.phone().equals(customer.getPhone())
                && customerRepository.existsByPhone(request.phone())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Telefone ja cadastrado"
            );
        }

        if (hasText(request.email())
                && !request.email().equals(customer.getEmail())
                && customerRepository.existsByEmail(request.email())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email ja cadastrado"
            );
        }

        customer.update(
                request.firstName(),
                request.lastName(),
                request.phone(),
                normalizeEmail(request.email()),
                request.address()
        );

        Customer updatedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(updatedCustomer);
    }

    public void delete(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client id not found"
                ));

        customerRepository.delete(customer);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String normalizeEmail(String email) {
        return hasText(email) ? email : null;
    }
}



