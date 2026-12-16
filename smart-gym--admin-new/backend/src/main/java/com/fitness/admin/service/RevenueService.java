package com.fitness.admin.service;

import com.fitness.admin.config.DatabaseConfig;
import com.fitness.admin.model.RevenueRecord;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class RevenueService {
    private static final String COLLECTION_NAME = "revenue_records";

    /**
     * Gets all monthly revenue transactional records from MongoDB.
     */
    public List<RevenueRecord> getRevenueRecords() {
        List<RevenueRecord> list = new ArrayList<>();
        MongoDatabase db = DatabaseConfig.getDatabase();
        MongoCollection<Document> collection = db.getCollection(COLLECTION_NAME);

        for (Document doc : collection.find()) {
            RevenueRecord record = new RevenueRecord(
                doc.getObjectId("_id").toHexString(),
                doc.getString("userName"),
                doc.getString("userId"),
                doc.getString("role"),
                doc.getString("serviceName"),
                doc.getString("paymentType"),
                doc.getString("paymentDate"),
                doc.getString("paymentStatus"),
                doc.getDouble("amount")
            );
            list.add(record);
        }

        // Return fallback mock data if collection is empty
        if (list.isEmpty()) {
            list.add(new RevenueRecord("R1", "Amal Martin", "22MCA404", "Student", "Annual Plan", "Cash", "Jan 12, 2027", "Paid", 11000.0));
            list.add(new RevenueRecord("R2", "Joyal Saji", "22MCA404", "Student", "Monthly Plan", "UPI", "Nov 01, 2026", "Paid", 800.0));
            list.add(new RevenueRecord("R3", "Pooja Prasad", "KJ22F0192", "Staff", "Monthly Plan", "UPI", "Oct 15, 2026", "Paid", 650.0));
            list.add(new RevenueRecord("R4", "Basil Lal", "KJ22F0192", "Staff", "Annual Plan", "UPI", "Mar 05, 2027", "Paid", 10000.0));
            list.add(new RevenueRecord("R5", "Avin Saji", "22MCA404", "Student", "Monthly Plan", "Cash", "Nov 20, 2026", "Paid", 800.0));
        }

        return list;
    }
}
