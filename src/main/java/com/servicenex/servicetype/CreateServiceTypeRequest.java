package com.servicenex.servicetype;

import jakarta.validation.constraints.NotBlank;

public record CreateServiceTypeRequest(
        @NotBlank String name,
        @NotBlank String description) {
}
