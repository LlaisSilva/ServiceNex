package com.servicenex.servicetype;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ServiceTypeMapper {
    ServiceTypeResponse toResponse(ServiceType service);
}
