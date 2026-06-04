package com.gym.config;

import io.vertx.core.Vertx;

import io.vertx.core.json.JsonObject;

import io.vertx.ext.mongo.MongoClient;

public class MongoConfig {

    private static MongoClient mongoClient;

    // Initialize MongoDB
    public static void initialize(Vertx vertx) {

        JsonObject config = new JsonObject()

            // MongoDB URL
            .put(

                "connection_string",

                "mongodb://localhost:27017"

            )

            // Database Name
            .put(

                "db_name",

                "college_gym_management"

            );

        mongoClient = MongoClient.createShared(

            vertx,

            config

        );

        System.out.println(

            "MongoDB Connected Successfully"

        );

    }

    // Return Mongo Client
    public static MongoClient getMongoClient() {

        return mongoClient;

    }

}