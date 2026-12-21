package com.servicenex;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration
public class TestContainersConfiguration {
    @Bean
    @ServiceConnection
    PostgreSQLContainer postgreSQLContainer(){
        return new PostgreSQLContainer("postgres:16-alpine")
                .withDatabaseName("servicenex_test")
                .withUsername("test")
                .withPassword("test");
    }


}
