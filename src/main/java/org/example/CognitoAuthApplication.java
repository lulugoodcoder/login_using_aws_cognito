package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for AWS Cognito authentication demo.
 */
@SpringBootApplication
public class CognitoAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(CognitoAuthApplication.class, args);
    }
}
