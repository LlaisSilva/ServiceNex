
package com.servicenex.servicetype;

import com.servicenex.TestContainersConfiguration;
import com.servicenex.testutil.TestDatabaseCleaner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestContainersConfiguration.class)
@AutoConfigureMockMvc
public class ServiceTypeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ServiceTypeRepository serviceTypeRepository;

    @Autowired
    private TestDatabaseCleaner testDatabaseCleaner;

    @BeforeEach
    void setUp() {
        testDatabaseCleaner.clean();
    }

    @Test
    void shouldCreateServiceType_whenRequestIsValid() throws Exception {
        CreateServiceTypeRequest request =
                ServiceTypeTestFactory.createRequest();

        mockMvc.perform(post("/service-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Screen change"))
                .andExpect(jsonPath("$.description")
                        .value("Device screen replacement"))
                .andExpect(jsonPath("$.active").value(true));

        assertThat(serviceTypeRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldReturnServiceType_whenIdExists() throws Exception {
        ServiceType serviceType =
                serviceTypeRepository.save(
                        ServiceTypeTestFactory.createServiceType()
                );

        mockMvc.perform(get("/service-types/{id}", serviceType.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(serviceType.getId()))
                .andExpect(jsonPath("$.name").value("Screen change"))
                .andExpect(jsonPath("$.description")
                        .value("Device screen replacement"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldReturnNotFound_whenIdDoesNotExist() throws Exception {
        mockMvc.perform(get("/service-types/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAllServiceTypes_whenServiceTypesExist() throws Exception {
        serviceTypeRepository.save(
                ServiceTypeTestFactory.createServiceType()
        );

        serviceTypeRepository.save(
                ServiceTypeTestFactory.createServiceType(
                        "Battery change",
                        "Battery replacement"
                )
        );

        mockMvc.perform(get("/service-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name")
                        .value(org.hamcrest.Matchers.containsInAnyOrder(
                                "Screen change",
                                "Battery change"
                        )));
    }

    @Test
    void shouldUpdateServiceType_whenRequestIsValid() throws Exception {
        ServiceType serviceType =
                serviceTypeRepository.save(
                        ServiceTypeTestFactory.createServiceType()
                );

        UpdateServiceTypeRequest request =
                ServiceTypeTestFactory.updateRequest(
                        "Display change",
                        "Full display replacement",
                        null
                );

        mockMvc.perform(patch("/service-types/{id}", serviceType.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Display change"))
                .andExpect(jsonPath("$.description")
                        .value("Full display replacement"))
                .andExpect(jsonPath("$.active").value(true));

        ServiceType updatedServiceType =
                serviceTypeRepository.findById(serviceType.getId())
                        .orElseThrow();

        assertThat(updatedServiceType.getName())
                .isEqualTo("Display change");

        assertThat(updatedServiceType.getDescription())
                .isEqualTo("Full display replacement");

        assertThat(updatedServiceType.isActive()).isTrue();
    }

    @Test
    void shouldReturnBadRequest_whenNameIsBlank() throws Exception {
        ServiceType serviceType =
                serviceTypeRepository.save(
                        ServiceTypeTestFactory.createServiceType()
                );

        UpdateServiceTypeRequest request =
                ServiceTypeTestFactory.updateRequest(
                        "   ",
                        null,
                        null
                );

        mockMvc.perform(patch("/service-types/{id}", serviceType.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflict_whenNameAlreadyExists() throws Exception {
        serviceTypeRepository.save(
                ServiceTypeTestFactory.createServiceType(
                        "Battery change",
                        "Battery replacement"
                )
        );

        ServiceType serviceType =
                serviceTypeRepository.save(
                        ServiceTypeTestFactory.createServiceType()
                );

        UpdateServiceTypeRequest request =
                ServiceTypeTestFactory.updateRequest(
                        "Battery change",
                        null,
                        null
                );

        mockMvc.perform(patch("/service-types/{id}", serviceType.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldDeactivateServiceType_whenIdExists() throws Exception {
        ServiceType serviceType =
                serviceTypeRepository.save(
                        ServiceTypeTestFactory.createServiceType()
                );

        mockMvc.perform(delete(
                        "/service-types/{id}",
                        serviceType.getId()
                ))
                .andExpect(status().isNoContent());

        ServiceType deactivatedServiceType =
                serviceTypeRepository.findById(serviceType.getId())
                        .orElseThrow();

        assertThat(deactivatedServiceType.isActive()).isFalse();
    }

    @Test
    void shouldReturnNotFound_whenDeactivatingNonExistingServiceType()
            throws Exception {
        mockMvc.perform(delete("/service-types/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}