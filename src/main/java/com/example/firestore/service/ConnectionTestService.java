package com.example.firestore.service;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoIterable;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ConnectionTestService {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionTestService.class);

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private MongoClient mongoClient;

    @Value("${spring.data.mongodb.database}")
    private String databaseName;

    @Value("${app.monitoring.test-collection}")
    private String testCollection;

    @Value("${app.monitoring.enable-continuous-monitoring}")
    private boolean enableContinuousMonitoring;

    private long queryCount = 0;
    private long successCount = 0;
    private long failureCount = 0;

    public void testConnection() {
        logger.info("=================================================");
        logger.info("Testing MongoDB connection to Cloud Firestore...");
        logger.info("=================================================");

        try {
            // Test 1: Basic connection test
            testBasicConnection();

            // Test 2: Database ping
            testDatabasePing();

            // Test 3: List collections
            testListCollections();

            // Test 4: Test simple document operations
            testDocumentOperations();

            logger.info("=================================================");
            logger.info("✅ All connection tests completed successfully!");
            logger.info("✅ Connection to Cloud Firestore is working properly");
            logger.info("=================================================");

        } catch (Exception e) {
            logger.error("=================================================");
            logger.error("❌ Connection test failed!");
            logger.error("❌ Error: {}", e.getMessage());
            logger.error("=================================================");
            throw new RuntimeException("Failed to connect to Cloud Firestore", e);
        }
    }

    private void testBasicConnection() {
        logger.info("Test 1: Basic Connection Test");
        try {
            MongoDatabase database = mongoClient.getDatabase(databaseName);
            logger.info("✅ Successfully connected to database: {}", database.getName());
            logger.info("   Database instance: {}", database.toString());
        } catch (Exception e) {
            logger.error("❌ Basic connection test failed: {}", e.getMessage());
            throw e;
        }
    }

    private void testDatabasePing() {
        logger.info("Test 2: Database Ping Test");
        try {
            Document pingResult = mongoTemplate.getDb().runCommand(new Document("ping", 1));
            logger.info("✅ Database ping successful");
            logger.info("   Ping result: {}", pingResult.toJson());
        } catch (Exception e) {
            logger.error("❌ Database ping failed: {}", e.getMessage());
            throw e;
        }
    }

    private void testListCollections() {
        logger.info("Test 3: List Collections Test");
        try {
            MongoIterable<String> collections = mongoTemplate.getDb().listCollectionNames();
            List<String> collectionList = new ArrayList<>();
            for (String collection : collections) {
                collectionList.add(collection);
            }
            
            logger.info("✅ Successfully retrieved collections list");
            logger.info("   Total collections: {}", collectionList.size());
            if (!collectionList.isEmpty()) {
                logger.info("   Collections: {}", collectionList);
            } else {
                logger.info("   No collections found (this is normal for a new database)");
            }
        } catch (Exception e) {
            logger.error("❌ List collections test failed: {}", e.getMessage());
            throw e;
        }
    }

    private void testDocumentOperations() {
        logger.info("Test 4: Document Operations Test");
        String testCollection = "connection_test";
        
        try {
            // Create a test document
            Document testDoc = new Document("test", true)
                    .append("timestamp", new Date())
                    .append("message", "Connection test from Spring Data MongoDB")
                    .append("database", databaseName);
            
            // Insert the document
            mongoTemplate.getCollection(testCollection).insertOne(testDoc);
            logger.info("✅ Successfully inserted test document");
            logger.info("   Collection: {}", testCollection);
            logger.info("   Document ID: {}", testDoc.getObjectId("_id"));
            
            // Count documents in the test collection
            long count = mongoTemplate.getCollection(testCollection).countDocuments();
            logger.info("✅ Document count in test collection: {}", count);
            
            // Query the document back
            Document foundDoc = mongoTemplate.getCollection(testCollection)
                    .find(new Document("test", true))
                    .first();
                    
            if (foundDoc != null) {
                logger.info("✅ Successfully queried test document");
                logger.info("   Retrieved document: {}", foundDoc.toJson());
            }
            
            // Clean up - delete the test document
            mongoTemplate.getCollection(testCollection).deleteOne(new Document("_id", testDoc.getObjectId("_id")));
            logger.info("✅ Test document cleaned up successfully");
            
        } catch (Exception e) {
            logger.error("❌ Document operations test failed: {}", e.getMessage());
            throw e;
        }
    }

    @Scheduled(fixedRate = 1000) // Run every 1 second
    public void continuousConnectionMonitoring() {
        if (!enableContinuousMonitoring) {
            return;
        }

        queryCount++;
        long startTime = System.currentTimeMillis();
        
        try {
            // Simple collection query - count documents
            long count = mongoTemplate.getCollection(testCollection).countDocuments();
            long duration = System.currentTimeMillis() - startTime;
            successCount++;
            
            // Log every 10th query for less verbose output, but log all failures
            if (queryCount % 10 == 0) {
                logger.info("Query #{}: Collection '{}' count={}, duration={}ms, success_rate={}/{}", 
                    queryCount, testCollection, count, duration, successCount, queryCount);
            }
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            failureCount++;
            
            logger.error("Query #{}: FAILED after {}ms - {}, success_rate={}/{}", 
                queryCount, duration, e.getMessage(), successCount, queryCount);
            
            // Log full stack trace for the first few failures or every 10th failure
            if (failureCount <= 3 || failureCount % 10 == 0) {
                logger.error("Full error details:", e);
            }
        }
    }

    public void logConnectionStats() {
        logger.info("Connection Statistics: Total queries={}, Successes={}, Failures={}, Success rate={}%", 
            queryCount, successCount, failureCount, 
            queryCount > 0 ? (successCount * 100 / queryCount) : 0);
    }
}
