package com.servicenex.servicetype;

import com.servicenex.customer.Customer;
import com.servicenex.customer.CustomerResponse;
import com.servicenex.customer.UpdateCustomerRequest;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.util.StringUtils.hasText;


@Service
@RequiredArgsConstructor
public class ServiceTypeService {

    private final ServiceTypeRepository serviceRepository;
    private final ServiceTypeMapper serviceMapper;

    public ServiceTypeResponse create(CreateServiceTypeRequest request){
        ServiceType serviceType = ServiceType.builder()
                .name(request.name())
                .description(request.description())
                .build();

        ServiceType savedServiceType = serviceRepository.save(serviceType);
        return serviceMapper.toResponse(savedServiceType);
    }
    public ServiceTypeResponse findById(Long id) {
        ServiceType serviceType = serviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client id not found"
                ));
        return serviceMapper.toResponse(serviceType);
    }
    public List<ServiceTypeResponse> findAll(){
        return serviceRepository.findAll()
                .stream()
                .map(serviceMapper::toResponse)
                .toList();
    }

    public ServiceTypeResponse update(Long id, UpdateServiceTypeRequest request) {

        ServiceType serviceType = serviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service type id not found"
                ));

        if (request.name() != null && !hasText(request.name())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name cannot be blank"
            );
        }

        if (request.description() != null && !hasText(request.description())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Description cannot be blank"
            );
        }

        if (hasText(request.name())
                && !request.name().equals(serviceType.getName())
                && serviceRepository.existsByName(request.name())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Service type already exists"
            );
        }

        serviceType.update(
                request.name(),
                request.description(),
                request.active()
        );

        ServiceType updatedServiceType = serviceRepository.save(serviceType);

        return serviceMapper.toResponse(updatedServiceType);
    }

    public void deactivate(Long id) {
        ServiceType serviceType = serviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service type id not found"
                ));

        serviceType.update(null, null, false);

        serviceRepository.save(serviceType);
    }



}




