package com.fitness.admin.service;

import com.fitness.admin.config.DatabaseConfig;
import com.fitness.admin.model.DashboardStats;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;

public class DashboardService {
    private static final String COLLECTION_NAME = "dashboard_stats";

    /**
     * Fetches dashboard statistics from MongoDB.
     * Maps the Bson Document retrieved from MongoDB into our DashboardStats model object.
     */
    public DashboardStats getDashboardStats() {
        MongoDatabase db = DatabaseConfig.getDatabase();
        MongoCollection<Document> collection = db.getCollection(COLLECTION_NAME);

        // Fetch the active stats record
        Document doc = collection.find().first();
        
        if (doc == null) {
            // Return fallback mock data if db is empty (so it runs out of the box)
            return getMockStats();
        }

        DashboardStats stats = new DashboardStats();
        stats.setTotalMembers(doc.getInteger("totalMembers", 0));
        stats.setActiveSubscriptions(doc.getInteger("activeSubscriptions", 0));
        stats.setMonthlyRevenue(doc.getDouble("monthlyRevenue"));
        stats.setTotalCheckIns(doc.getInteger("totalCheckIns", 0));

        // Map memberTypeDistribution
        Document distDoc = (Document) doc.get("memberTypeDistribution");
        if (distDoc != null) {
            Map<String, Double> dist = new HashMap<>();
            dist.put("Students", distDoc.getDouble("students"));
            dist.put("Staff", distDoc.getDouble("staff"));
            stats.setMemberTypeDistribution(dist);
        }

        // Map subscriptionTypes
        Document subTypesDoc = (Document) doc.get("subscriptionTypes");
        if (subTypesDoc != null) {
            Map<String, Integer> types = new HashMap<>();
            types.put("Monthly", subTypesDoc.getInteger("monthly", 0));
            types.put("Annual", subTypesDoc.getInteger("annual", 0));
            stats.setSubscriptionTypes(types);
        }

        return stats;
    }

    private DashboardStats getMockStats() {
        Map<String, Double> dist = new HashMap<>();
        dist.put("Students", 70.0);
        dist.put("Staff", 30.0);

        Map<String, Integer> types = new HashMap<>();
        types.put("Monthly", 400);
        types.put("Annual", 600);

        return new DashboardStats(1248, 986, 42500.0, 8432, dist, types);
    }
}
