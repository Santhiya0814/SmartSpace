package com.smartspace.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.net.URISyntaxException;

@Component
public class MongoConfigDebugger {

    private static final Logger logger = LoggerFactory.getLogger(MongoConfigDebugger.class);

    @Value("${spring.data.mongodb.uri:NOT_SET}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database:NOT_SET}")
    private String database;

    private final Environment env;

    public MongoConfigDebugger(Environment env) {
        this.env = env;
    }

    @jakarta.annotation.PostConstruct
    public void init() {
        logger.info("=============================================");
        logger.info("MongoDB Configuration Debugger");
        logger.info("=============================================");
        
        // Check environment variable
        String envVar = System.getenv("MONGODB_URI");
        logger.info("Environment Variable MONGODB_URI: {}", envVar != null ? maskUri(envVar) : "NOT SET");
        
        // Print loaded properties
        logger.info("Loaded spring.data.mongodb.uri: {}", maskUri(mongoUri));
        logger.info("Loaded spring.data.mongodb.database: {}", database);
        
        logger.info("=============================================");
    }

    private String maskUri(String uriStr) {
        if ("NOT_SET".equals(uriStr)) return uriStr;
        try {
            // Very basic masking for mongodb+srv://username:password@cluster...
            if (uriStr.startsWith("mongodb+srv://") || uriStr.startsWith("mongodb://")) {
                int atIndex = uriStr.indexOf("@");
                if (atIndex > 0) {
                    int colonIndex = uriStr.indexOf(":", uriStr.indexOf("://") + 3);
                    if (colonIndex > 0 && colonIndex < atIndex) {
                        return uriStr.substring(0, colonIndex + 1) + "*******" + uriStr.substring(atIndex);
                    }
                }
            }
        } catch (Exception e) {
            // Ignore masking error
        }
        return "MASKED_DUE_TO_ERROR";
    }
}
