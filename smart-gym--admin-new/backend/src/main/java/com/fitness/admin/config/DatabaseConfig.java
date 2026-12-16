package com.fitness.admin.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class DatabaseConfig {
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "fitness_centre_db";
    
    private static MongoClient mongoClient = null;

    /**
     * Initializes and returns the MongoDB Client.
     * Reuses the client instance (Singleton pattern) to avoid opening too many connections.
     */
    public static synchronized MongoClient getMongoClient() {
        if (mongoClient == null) {
            try {
                System.out.println("Connecting to MongoDB at: " + CONNECTION_STRING);
                mongoClient = MongoClients.create(CONNECTION_STRING);
                System.out.println("MongoDB client successfully initialized!");
            } catch (Exception e) {
                System.err.println("Error initializing MongoDB client: " + e.getMessage());
                throw e;
            }
        }
        return mongoClient;
    }

    /**
     * Retrieves the fitness center database reference.
     */
    public static MongoDatabase getDatabase() {
        return getMongoClient().getDatabase(DATABASE_NAME);
    }

    /**
     * Closes the MongoDB connection client.
     */
    public static synchronized void closeConnection() {
        if (mongoClient != null) {
            System.out.println("Closing MongoDB Client connection...");
            mongoClient.close();
            mongoClient = null;
        }
    }
}
