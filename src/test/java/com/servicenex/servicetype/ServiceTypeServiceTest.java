package com.servicenex.servicetype;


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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServiceTypeServiceTest {

    @Mock
    private ServiceTypeRepository serviceTypeRepository;

    @Mock
    private ServiceTypeMapper serviceTypeMapper;

    @InjectMocks
    private ServiceTypeService serviceTypeService;

    private ServiceType serviceType;
    private ServiceTypeResponse serviceTypeResponse;
    private CreateServiceTypeRequest createRequest;
    private UpdateServiceTypeRequest updateRequest;

    @BeforeEach
    void setUp() {
        serviceType = ServiceTypeTestFactory.createServiceType();
        createRequest = ServiceTypeTestFactory.createRequest();

        updateRequest = ServiceTypeTestFactory.updateRequest(
                "Display change",
                "Full display replacement",
                null
        );

        serviceTypeResponse = createResponse(
                1L,
                "Screen change",
                "Device screen replacement",
                true
        );
    }

    private ServiceTypeResponse createResponse(
            Long id, String name, String description, boolean active) {
        return new ServiceTypeResponse(id, name, description, active);
    }

    @Test
    void shouldCreateAndReturnServiceType_whenRequestIsValid() {
        when(serviceTypeRepository.save(any(ServiceType.class)))
                .thenReturn(serviceType);

        when(serviceTypeMapper.toResponse(serviceType))
                .thenReturn(serviceTypeResponse);

        ServiceTypeResponse result = serviceTypeService.create(createRequest);

        ArgumentCaptor<ServiceType> captor =
                ArgumentCaptor.forClass(ServiceType.class);

        verify(serviceTypeRepository).save(captor.capture());

        ServiceType savedServiceType = captor.getValue();

        assertEquals("Screen change", savedServiceType.getName());
        assertEquals(
                "Device screen replacement",
                savedServiceType.getDescription()
        );
        assertTrue(savedServiceType.isActive());

        assertEquals(serviceTypeResponse, result);

        verify(serviceTypeMapper).toResponse(serviceType);
    }

    @Test
    void shouldReturnServiceType_whenIdExists() {
        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        when(serviceTypeMapper.toResponse(serviceType))
                .thenReturn(serviceTypeResponse);

        ServiceTypeResponse result = serviceTypeService.findById(1L);

        assertEquals(serviceTypeResponse, result);

        verify(serviceTypeRepository).findById(1L);
        verify(serviceTypeMapper).toResponse(serviceType);
    }

    @Test
    void shouldThrowNotFound_whenIdDoesNotExist() {
        when(serviceTypeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceTypeService.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.NOT_FOUND
                );

        verify(serviceTypeRepository).findById(99L);
        verifyNoInteractions(serviceTypeMapper);
    }

    @Test
    void shouldReturnServiceTypes_whenServiceTypesExist() {
        ServiceType secondServiceType =
                ServiceTypeTestFactory.createServiceType(
                        "Battery change",
                        "Battery replacement"
                );

        ServiceTypeResponse secondResponse = createResponse(
                2L,
                "Battery change",
                "Battery replacement",
                true
        );

        when(serviceTypeRepository.findAll())
                .thenReturn(List.of(serviceType, secondServiceType));

        when(serviceTypeMapper.toResponse(serviceType))
                .thenReturn(serviceTypeResponse);

        when(serviceTypeMapper.toResponse(secondServiceType))
                .thenReturn(secondResponse);

        List<ServiceTypeResponse> result = serviceTypeService.findAll();

        assertEquals(2, result.size());
        assertEquals(serviceTypeResponse, result.get(0));
        assertEquals(secondResponse, result.get(1));

        verify(serviceTypeRepository).findAll();
        verify(serviceTypeMapper, times(2))
                .toResponse(any(ServiceType.class));
    }

    @Test
    void shouldReturnEmptyList_whenThereAreNoServiceTypes() {
        when(serviceTypeRepository.findAll())
                .thenReturn(List.of());

        List<ServiceTypeResponse> result = serviceTypeService.findAll();

        assertTrue(result.isEmpty());

        verify(serviceTypeRepository).findAll();
        verifyNoInteractions(serviceTypeMapper);
    }

    @Test
    void shouldUpdateAndReturnServiceType_whenRequestIsValid() {
        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        when(serviceTypeRepository.save(serviceType))
                .thenReturn(serviceType);

        ServiceTypeResponse updatedResponse = createResponse(
                1L,
                "Display change",
                "Full display replacement",
                true
        );

        when(serviceTypeMapper.toResponse(serviceType))
                .thenReturn(updatedResponse);

        ServiceTypeResponse result =
                serviceTypeService.update(1L, updateRequest);

        assertEquals("Display change", serviceType.getName());
        assertEquals(
                "Full display replacement",
                serviceType.getDescription()
        );
        assertTrue(serviceType.isActive());

        assertEquals(updatedResponse, result);

        verify(serviceTypeRepository).findById(1L);
        verify(serviceTypeRepository).save(serviceType);
        verify(serviceTypeMapper).toResponse(serviceType);
    }

    @Test
    void shouldThrowNotFound_whenUpdatingNonExistingServiceType() {
        when(serviceTypeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> serviceTypeService.update(99L, updateRequest)
        )
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.NOT_FOUND
                );

        verify(serviceTypeRepository).findById(99L);
        verify(serviceTypeRepository, never()).save(any());
        verifyNoInteractions(serviceTypeMapper);
    }

    @Test
    void shouldThrowBadRequest_whenNameIsBlank() {
        UpdateServiceTypeRequest request =
                ServiceTypeTestFactory.updateRequest("   ", null, null);

        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        assertThatThrownBy(() -> serviceTypeService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.BAD_REQUEST
                );

        verify(serviceTypeRepository, never()).save(any());
        verifyNoInteractions(serviceTypeMapper);
    }

    @Test
    void shouldThrowBadRequest_whenDescriptionIsBlank() {
        UpdateServiceTypeRequest request =
                ServiceTypeTestFactory.updateRequest(null, "   ", null);

        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        assertThatThrownBy(() -> serviceTypeService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.BAD_REQUEST
                );

        verify(serviceTypeRepository, never()).save(any());
        verifyNoInteractions(serviceTypeMapper);
    }

    @Test
    void shouldThrowConflict_whenNameAlreadyExists() {
        UpdateServiceTypeRequest request =
                ServiceTypeTestFactory.updateRequest(
                        "Battery change",
                        null,
                        null
                );

        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        when(serviceTypeRepository.existsByName("Battery change"))
                .thenReturn(true);

        assertThatThrownBy(() -> serviceTypeService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.CONFLICT
                );

        verify(serviceTypeRepository, never()).save(any());
        verifyNoInteractions(serviceTypeMapper);
    }

    @Test
    void shouldDeactivateServiceType_whenIdExists() {
        when(serviceTypeRepository.findById(1L))
                .thenReturn(Optional.of(serviceType));

        when(serviceTypeRepository.save(serviceType))
                .thenReturn(serviceType);

        serviceTypeService.deactivate(1L);

        assertFalse(serviceType.isActive());

        verify(serviceTypeRepository).findById(1L);
        verify(serviceTypeRepository).save(serviceType);
    }

    @Test
    void shouldThrowNotFound_whenDeactivatingNonExistingServiceType() {
        when(serviceTypeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceTypeService.deactivate(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue(
                        "statusCode", HttpStatus.NOT_FOUND
                );

        verify(serviceTypeRepository, never()).save(any());
    }
}
