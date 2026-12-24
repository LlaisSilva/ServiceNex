package com.servicenex.servicetype;

import com.servicenex.customer.CustomerResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/service-types")
@RequiredArgsConstructor
public class ServiceTypeController {
    private final ServiceTypeService serviceTypeService;

    @PostMapping
    public ResponseEntity<ServiceTypeResponse> create(
            @Valid @RequestBody CreateServiceTypeRequest request){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(serviceTypeService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceTypeResponse> getById(@PathVariable Long id){
        return ResponseEntity.ok(serviceTypeService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<ServiceTypeResponse>> getAll(){
        return ResponseEntity.ok(serviceTypeService.findAll());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ServiceTypeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateServiceTypeRequest request){
        return ResponseEntity.ok(serviceTypeService.update(id, request));

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        serviceTypeService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

}
