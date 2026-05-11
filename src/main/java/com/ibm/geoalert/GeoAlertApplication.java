package com.ibm.geoalert;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

/**
 * GeoAlert Enterprise Application
 * Main entry point for the Spring Boot application
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class GeoAlertApplication {

    public static void main(String[] args) {
        SpringApplication.run(GeoAlertApplication.class, args);
    }

    /**
     * RestTemplate bean for HTTP client operations
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

// Made with Bob