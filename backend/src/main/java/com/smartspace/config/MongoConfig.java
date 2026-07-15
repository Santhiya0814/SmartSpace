package com.smartspace.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Configuration for MongoDB.
 *
 * <p>Enables automatic auditing to populate fields like {@code @CreatedDate}
 * and {@code @LastModifiedDate} in MongoDB document models.</p>
 */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
