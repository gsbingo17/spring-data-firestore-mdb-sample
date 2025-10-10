package com.example.firestore.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.concurrent.TimeUnit;

@Configuration
public class MongoConfig extends AbstractMongoClientConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(MongoConfig.class);

    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database}")
    private String databaseName;

    @Value("${spring.data.mongodb.min-connections-per-host}")
    private int minConnectionsPerHost;

    @Value("${spring.data.mongodb.max-connections-per-host}")
    private int maxConnectionsPerHost;

    @Override
    protected String getDatabaseName() {
        return databaseName;
    }

    @Bean
    @Override
    public MongoClient mongoClient() {
        logger.info("Creating MongoDB client for Firestore connection...");
        logger.info("Connection URI: {}", mongoUri.replaceAll("://[^@]+@", "://***:***@"));
        logger.info("Database name: {}", databaseName);
        logger.info("Min connections per host: {}", minConnectionsPerHost);
        logger.info("Max connections per host: {}", maxConnectionsPerHost);

        ConnectionString connectionString = new ConnectionString(mongoUri);
        
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .applyToConnectionPoolSettings(builder -> 
                    builder.maxConnectionIdleTime(30, TimeUnit.SECONDS)
                           .maxConnectionLifeTime(60, TimeUnit.SECONDS)
                           .minSize(minConnectionsPerHost)
                           .maxSize(maxConnectionsPerHost))
                .applyToSocketSettings(builder -> 
                    builder.connectTimeout(30, TimeUnit.SECONDS)
                           .readTimeout(60, TimeUnit.SECONDS))
                .build();

        MongoClient client = MongoClients.create(settings);
        logger.info("MongoDB client created successfully for Firestore");
        
        return client;
    }

    @Bean
    public MongoTemplate mongoTemplate() {
        logger.info("Creating MongoTemplate bean...");
        MongoTemplate template = new MongoTemplate(mongoClient(), getDatabaseName());
        logger.info("MongoTemplate created successfully");
        return template;
    }
}
