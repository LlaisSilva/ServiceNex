
package com.servicenex.customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerResponse customerResponse;
    private CustomerResponse updatedCustomerResponse;
    private CreateCustomerRequest createRequest;
    private UpdateCustomerRequest updateRequest;

    @BeforeEach
    void setUp() {

        customer = CustomerTestFactory.createCustomer();

        customerResponse = new CustomerResponse(
                1L,"Joao", "Silva", "551192200505",
                "joao@email.com", "Rua A"
        );

        updatedCustomerResponse = new CustomerResponse(
                1L,"Joao", "Silva", "551199999999",
                "joao@email.com", "Rua B"
        );

        createRequest = new CreateCustomerRequest(
                "Joao", "Silva", "551192200505",
                "joao@email.com", "Rua A"
        );

        updateRequest = new UpdateCustomerRequest(
                "Joao", "Silva", "551199999999",
                "joao@email.com", "Rua B"
        );
    }

    @Test
    void shouldThrowConflict_whenPhoneAlreadyExists() {

        when(customerRepository.existsByPhone(createRequest.phone()))
                .thenReturn(true);

        assertThatThrownBy(() -> customerService.create(createRequest))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.CONFLICT
                );

        verify(customerRepository, never()).save(any(Customer.class));
        verify(customerRepository, never()).existsByEmail(anyString());
    }

    @Test
    void shouldThrowConflict_whenEmailAlreadyExists() {

        when(customerRepository.existsByPhone(createRequest.phone()))
                .thenReturn(false);

        when(customerRepository.existsByEmail(createRequest.email()))
                .thenReturn(true);

        assertThatThrownBy(() -> customerService.create(createRequest))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.CONFLICT
                );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldCreateCustomer_whenPhoneDoesNotExist() {

        when(customerRepository.existsByPhone(createRequest.phone()))
                .thenReturn(false);

        when(customerRepository.existsByEmail(createRequest.email()))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(customer);

        when(customerMapper.toResponse(any(Customer.class)))
                .thenReturn(customerResponse);

        CustomerResponse result = customerService.create(createRequest);

        ArgumentCaptor<Customer> customerCaptor =
                ArgumentCaptor.forClass(Customer.class);

        verify(customerRepository).save(customerCaptor.capture());

        Customer capturedCustomer = customerCaptor.getValue();

        assertThat(capturedCustomer.getFirstName()).isEqualTo("Joao");
        assertThat(capturedCustomer.getLastName()).isEqualTo("Silva");
        assertThat(capturedCustomer.getPhone()).isEqualTo("551192200505");
        assertThat(capturedCustomer.getEmail()).isEqualTo("joao@email.com");
        assertThat(capturedCustomer.getAddress()).isEqualTo("Rua A");

        assertThat(result).isEqualTo(customerResponse);
    }

    @Test
    void shouldThrowNotFound_whenCustomerDoesNotExist() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById(1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.NOT_FOUND
                );
    }

    @Test
    void shouldReturnCustomer_whenCustomerExists() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerMapper.toResponse(customer))
                .thenReturn(customerResponse);

        CustomerResponse result = customerService.findById(1L);

        assertThat(result).isEqualTo(customerResponse);
    }

    @Test
    void shouldReturnAllCustomers_whenCustomersExist() {

        when(customerRepository.findAll())
                .thenReturn(List.of(customer));

        when(customerMapper.toResponse(customer))
                .thenReturn(customerResponse);

        List<CustomerResponse> result = customerService.findAll();

        assertThat(result)
                .hasSize(1)
                .containsExactly(customerResponse);
    }

    @Test
    void shouldReturnEmptyList_whenCustomersDoesNotExist() {

        when(customerRepository.findAll())
                .thenReturn(List.of());

        List<CustomerResponse> result = customerService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void shouldThrowNotFound_whenUpdatingNonExistentCustomer() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.update(1L, updateRequest))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.NOT_FOUND
                );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldThrowConflict_whenUpdatingToAnExistingPhone() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.existsByPhone(updateRequest.phone()))
                .thenReturn(true);

        assertThatThrownBy(() -> customerService.update(1L, updateRequest))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.CONFLICT
                );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldThrowConflict_whenUpdatingToAnExistingEmail() {

        UpdateCustomerRequest request = new UpdateCustomerRequest(
                "Joao",
                "Silva",
                customer.getPhone(),
                "outro@email.com",
                "Rua B"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.existsByEmail("outro@email.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> customerService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.CONFLICT
                );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldUpdateCustomer_whenRequestIsValid() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.existsByPhone(updateRequest.phone()))
                .thenReturn(false);

        when(customerRepository.save(customer))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(updatedCustomerResponse);

        CustomerResponse result = customerService.update(1L, updateRequest);

        assertThat(result).isEqualTo(updatedCustomerResponse);
        assertThat(customer.getFirstName()).isEqualTo("Joao");
        assertThat(customer.getPhone()).isEqualTo("551199999999");
        assertThat(customer.getEmail()).isEqualTo("joao@email.com");
        assertThat(customer.getAddress()).isEqualTo("Rua B");

        verify(customerRepository).save(customer);
    }

    @Test
    void shouldUpdateCustomer_whenPhoneAndEmailRemainTheSame() {

        UpdateCustomerRequest request = new UpdateCustomerRequest(
                "Joao",
                "Silva",
                customer.getPhone(),
                customer.getEmail(),
                "Rua B"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.save(customer))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(customerResponse);

        CustomerResponse result = customerService.update(1L, request);

        assertThat(result).isEqualTo(customerResponse);
        assertThat(customer.getPhone()).isEqualTo("551192200505");
        assertThat(customer.getEmail()).isEqualTo("joao@email.com");
        assertThat(customer.getAddress()).isEqualTo("Rua B");

        verify(customerRepository, never()).existsByPhone(anyString());
        verify(customerRepository, never()).existsByEmail(anyString());
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldThrowNotFound_whenDeletingNonExistentCustomer() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.delete(1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.NOT_FOUND
                );

        verify(customerRepository, never()).delete(any(Customer.class));
    }

    @Test
    void shouldDeleteCustomer_whenCustomerExists() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        customerService.delete(1L);

        verify(customerRepository).delete(customer);
    }
}
