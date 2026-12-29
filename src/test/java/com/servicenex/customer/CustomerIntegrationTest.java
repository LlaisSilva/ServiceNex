
package com.servicenex.customer;

import com.servicenex.TestContainersConfiguration;
import com.servicenex.testutil.TestDatabaseCleaner;
import com.servicenex.workorder.WorkOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestContainersConfiguration.class)
@AutoConfigureMockMvc
public class CustomerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WorkOrderRepository  workOrderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TestDatabaseCleaner testDatabaseCleaner;

    private static final String CUSTOMER_REQUEST = """
            {
                "firstName": "Maria",
                "lastName": "Silva",
                "phone": "5511988887777",
                "address": "Rua A",
                "email": "maria@email.com"
            }
            """;

    private static final String UPDATE_CUSTOMER_REQUEST = """
            {
                "firstName": "Joao",
                "lastName": "Silva",
                "phone": "551199999999",
                "email": "joao@email.com",
                "address": "Rua B"
            }
            """;


    @BeforeEach
    void setUp() {
       testDatabaseCleaner.clean();
    }

    private Customer saveCustomer() {
        return customerRepository.save(
                CustomerTestFactory.createCustomer()
        );
    }

    @Test
    void shouldCreateCustomer_whenRequestIsValid() throws Exception {

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Maria"))
                .andExpect(jsonPath("$.lastName").value("Silva"))
                .andExpect(jsonPath("$.phone").value("5511988887777"))
                .andExpect(jsonPath("$.email").value("maria@email.com"));

        Customer savedCustomer = customerRepository
                .findByPhone("5511988887777")
                .orElseThrow();

        assertThat(savedCustomer.getFirstName()).isEqualTo("Maria");
        assertThat(savedCustomer.getPhone()).isEqualTo("5511988887777");
        assertThat(savedCustomer.getEmail()).isEqualTo("maria@email.com");
    }

    @Test
    void shouldReturnConflict_whenPhoneAlreadyExists() throws Exception {

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_REQUEST))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_REQUEST))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnConflict_whenEmailAlreadyExists() throws Exception {

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_REQUEST))
                .andExpect(status().isCreated());

        String requestWithDifferentPhone = """
                {
                    "firstName": "Pedro",
                    "lastName": "Santos",
                    "phone": "5511977776666",
                    "email": "maria@email.com",
                    "address": "Rua C"
                }
                """;

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestWithDifferentPhone))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnBadRequest_whenFirstNameIsMissing() throws Exception {

        String request = """
                {
                    "lastName": "Silva",
                    "phone": "5511988887777",
                    "email": "maria@email.com"
                }
                """;

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequest_whenPhoneIsMissing() throws Exception {

        String request = """
                {
                    "firstName": "Maria",
                    "lastName": "Silva",
                    "email": "maria@email.com"
                }
                """;

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {

        String request = """
                {
                    "firstName": "Maria",
                    "lastName": "Silva",
                    "phone": "5511988887777",
                    "email": "email-invalido"
                }
                """;

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnCustomer_whenCustomerExists() throws Exception {

        Customer savedCustomer = saveCustomer();

        mockMvc.perform(get("/customers/{id}", savedCustomer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Joao"))
                .andExpect(jsonPath("$.lastName").value("Silva"))
                .andExpect(jsonPath("$.phone").value("551192200505"));
    }

    @Test
    void shouldReturnNotFound_whenCustomerDoesNotExist() throws Exception {

        mockMvc.perform(get("/customers/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAllCustomers_whenCustomersExist() throws Exception {

        saveCustomer();

        Customer secondCustomer = Customer.builder()
                .firstName("Pedro")
                .lastName("Santos")
                .phone("5511977776666")
                .email("pedro@email.com")
                .address("Rua C")
                .build();

        customerRepository.save(secondCustomer);

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnEmptyList_whenCustomersDoesNotExist() throws Exception {

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldUpdateCustomer_whenRequestIsValid() throws Exception {

        Customer savedCustomer = saveCustomer();

        mockMvc.perform(patch("/customers/{id}", savedCustomer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_CUSTOMER_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Joao"))
                .andExpect(jsonPath("$.phone").value("551199999999"))
                .andExpect(jsonPath("$.address").value("Rua B"));

        Customer updatedCustomer = customerRepository
                .findById(savedCustomer.getId())
                .orElseThrow();

        assertThat(updatedCustomer.getPhone()).isEqualTo("551199999999");
        assertThat(updatedCustomer.getAddress()).isEqualTo("Rua B");
    }

    @Test
    void shouldReturnNotFound_whenUpdatingNonExistentCustomer() throws Exception {

        mockMvc.perform(patch("/customers/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_CUSTOMER_REQUEST))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnConflict_whenUpdatingToAnExistingPhone() throws Exception {

        saveCustomer();

        Customer secondCustomer = Customer.builder()
                .firstName("Pedro")
                .lastName("Santos")
                .phone("5511977776666")
                .email("pedro@email.com")
                .address("Rua C")
                .build();

        Customer savedSecondCustomer = customerRepository.save(secondCustomer);

        String request = """
                {
                    "firstName": "Pedro",
                    "lastName": "Santos",
                    "phone": "551192200505",
                    "email": "pedro@email.com",
                    "address": "Rua C"
                }
                """;

        mockMvc.perform(patch(
                        "/customers/{id}",
                        savedSecondCustomer.getId()
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnConflict_whenUpdatingToAnExistingEmail() throws Exception {

        saveCustomer();

        Customer secondCustomer = Customer.builder()
                .firstName("Pedro")
                .lastName("Santos")
                .phone("5511977776666")
                .email("pedro@email.com")
                .address("Rua C")
                .build();

        Customer savedSecondCustomer = customerRepository.save(secondCustomer);

        String request = """
                {
                    "email": "joao@email.com"
                }
                """;

        mockMvc.perform(patch(
                        "/customers/{id}",
                        savedSecondCustomer.getId()
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFound_whenDeletingNonExistentCustomer() throws Exception {

        mockMvc.perform(delete("/customers/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteCustomer_whenCustomerExists() throws Exception {

        Customer savedCustomer = saveCustomer();

        mockMvc.perform(delete("/customers/{id}", savedCustomer.getId()))
                .andExpect(status().isNoContent());

        assertThat(customerRepository.findById(savedCustomer.getId()))
                .isEmpty();
    }
}
