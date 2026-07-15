package com.smartspace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SmartSpace AI - Intelligent House Floor Plan Recommendation System.
 *
 * <p>This application uses a rule-based recommendation engine to suggest
 * optimized floor plan layouts based on user requirements such as plot area,
 * budget, family size, and design preferences.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@SpringBootApplication
public class SmartSpaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartSpaceApplication.class, args);
    }
}
