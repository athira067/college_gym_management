package com.fitness.admin.service;

import com.fitness.admin.config.DatabaseConfig;
import com.fitness.admin.model.ServicePlan;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class ServicePlanService {
    private static final String COLLECTION_NAME = "service_plans";

    private MongoCollection<Document> getCollection() {
        MongoDatabase db = DatabaseConfig.getDatabase();
        return db.getCollection(COLLECTION_NAME);
    }

    /**
     * Gets all services list from MongoDB.
     */
    public List<ServicePlan> getServices() {
        List<ServicePlan> list = new ArrayList<>();
        MongoCollection<Document> collection = getCollection();

        for (Document doc : collection.find()) {
            ServicePlan service = new ServicePlan(
                doc.getObjectId("_id").toHexString(),
                doc.getString("serviceName"),
                doc.getString("category"),
                doc.getDouble("studentPrice"),
                doc.getDouble("staffPrice"),
                doc.getString("status")
            );
            list.add(service);
        }

        // Return mock data if database is empty
        if (list.isEmpty()) {
            list.add(new ServicePlan("1", "Monthly Plan", "Membership", 800.0, 650.0, "Active"));
            list.add(new ServicePlan("2", "Annual Plan", "Membership", 11000.0, 10000.0, "Active"));
        }

        return list;
    }

    /**
     * Creates a new service.
     */
    public ServicePlan addService(ServicePlan service) {
        MongoCollection<Document> collection = getCollection();
        ObjectId id = new ObjectId();
        
        Document doc = new Document("_id", id)
                .append("serviceName", service.getServiceName())
                .append("category", service.getCategory())
                .append("studentPrice", service.getStudentPrice())
                .append("staffPrice", service.getStaffPrice())
                .append("status", service.getStatus());
        
        collection.insertOne(doc);
        service.setId(id.toHexString());
        return service;
    }

    /**
     * Updates an existing service.
     */
    public boolean updateService(String id, ServicePlan service) {
        MongoCollection<Document> collection = getCollection();
        try {
            collection.updateOne(
                Filters.eq("_id", new ObjectId(id)),
                Updates.combine(
                    Updates.set("serviceName", service.getServiceName()),
                    Updates.set("category", service.getCategory()),
                    Updates.set("studentPrice", service.getStudentPrice()),
                    Updates.set("staffPrice", service.getStaffPrice()),
                    Updates.set("status", service.getStatus())
                )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating service plan: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a service by ID.
     */
    public boolean deleteService(String id) {
        MongoCollection<Document> collection = getCollection();
        try {
            collection.deleteOne(Filters.eq("_id", new ObjectId(id)));
            return true;
        } catch (Exception e) {
            System.err.println("Error deleting service plan: " + e.getMessage());
            return false;
        }
    }
}
