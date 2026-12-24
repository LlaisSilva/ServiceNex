
package com.servicenex.servicetype;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ServiceTypeTestFactory {


    public static ServiceType createServiceType() {
        return ServiceType.builder()
                .name("Screen change")
                .description("Device screen replacement")
                .build();
    }


    public static ServiceType createServiceType(
            String name, String description) {
        return ServiceType.builder()
                .name(name)
                .description(description)
                .build();
    }


    public static CreateServiceTypeRequest createRequest() {
        return new CreateServiceTypeRequest(
                "Screen change",
                "Device screen replacement"
        );
    }


    public static UpdateServiceTypeRequest updateRequest(
            String name, String description, Boolean active) {
        return new UpdateServiceTypeRequest(name, description, active);
    }
}
