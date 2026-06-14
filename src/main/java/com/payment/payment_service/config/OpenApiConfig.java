package com.payment.payment_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payment Service API")
                        .description("""
                                A full-featured payment processing system built with Spring Boot.

                                **Features:**
                                - Card issuance and lifecycle management
                                - Payment processing with fraud detection
                                - Kafka-based event streaming
                                - Refund processing
                                - Real-time notifications
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Billionaire")
                                .email("admin@payment.com"))
                        .license(new License()
                                .name("MIT License")))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("Local Development")))
                .tags(List.of(
                        new Tag().name("Payments").description("Initiate payments and refunds"),
                        new Tag().name("Cards").description("Card issuance and management"),
                        new Tag().name("Fraud").description("Fraud alerts and resolution"),
                        new Tag().name("Users").description("User management")));
    }
}