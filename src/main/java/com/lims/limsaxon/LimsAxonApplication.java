package com.lims.limsaxon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Application Class for LIMS Axon System
 * 
 * This is the entry point of our Spring Boot application.
 * @SpringBootApplication enables:
 * - Component scanning
 * - Auto-configuration
 * - Property support
 * 
 * Axon Framework is auto-configured through spring-boot-starter
 */
@SpringBootApplication
public class LimsAxonApplication {

    public static void main(String[] args) {
        SpringApplication.run(LimsAxonApplication.class, args);
        System.out.println("========================================");
        System.out.println("LIMS Axon Application Started!");
        System.out.println("REST API: http://localhost:8080");
        System.out.println("GraphQL: http://localhost:8080/graphiql");
        System.out.println("========================================");
    }
}
