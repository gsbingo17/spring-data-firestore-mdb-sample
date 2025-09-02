package com.example.firestore;

import com.example.firestore.service.ConnectionTestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories
public class FirestoreMongoApplication implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(FirestoreMongoApplication.class);

    @Autowired
    private ConnectionTestService connectionTestService;

    @Value("${app.name}")
    private String appName;

    @Value("${app.description}")
    private String appDescription;

    public static void main(String[] args) {
        logger.info("Starting Spring Data Firestore MongoDB Application...");
        SpringApplication.run(FirestoreMongoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("=================================================");
        logger.info("Application: {}", appName);
        logger.info("Description: {}", appDescription);
        logger.info("=================================================");
        
        // Test the MongoDB connection to Firestore
        connectionTestService.testConnection();
        
        logger.info("=================================================");
        logger.info("Application startup completed successfully!");
        logger.info("=================================================");
    }
}
