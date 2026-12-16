package com.fitness.admin;

import com.fitness.admin.config.DatabaseConfig;
import com.fitness.admin.model.DashboardStats;
import com.fitness.admin.model.RevenueRecord;
import com.fitness.admin.model.ServicePlan;
import com.fitness.admin.service.DashboardService;
import com.fitness.admin.service.RevenueService;
import com.fitness.admin.service.ServicePlanService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.List;

public class App {
    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   Fitness Centre Admin Backend Integration App  ");
        System.out.println("=================================================");
        
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try {
            // 1. Initialize MongoDB Client Config Connection
            // DatabaseConfig.getMongoClient();
            System.out.println("Initialized database configurations (Placeholders).");

            // 2. Instantiate and run Services
            DashboardService dashboardService = new DashboardService();
            ServicePlanService servicePlanService = new ServicePlanService();
            RevenueService revenueService = new RevenueService();

            // A. Test Dashboard Statistics Retrieval
            System.out.println("\n--- Querying Dashboard Statistics ---");
            DashboardStats stats = dashboardService.getDashboardStats();
            System.out.println(gson.toJson(stats));

            // B. Test Services List Retrieval
            System.out.println("\n--- Querying Service Plans ---");
            List<ServicePlan> services = servicePlanService.getServices();
            System.out.println(gson.toJson(services));

            // C. Test Add/Modify Service Plans
            System.out.println("\n--- Testing Service Plan Actions (Create Placeholder) ---");
            ServicePlan newPlan = new ServicePlan(null, "Zumba Add-On", "Add-On", 400.0, 500.0, "Active");
            System.out.println("Created memory service plan model: " + newPlan.getServiceName());
            // In a live DB this would run: servicePlanService.addService(newPlan);

            // D. Test Monthly Revenue Retrieval
            System.out.println("\n--- Querying Monthly Revenue Transaction Records ---");
            List<RevenueRecord> records = revenueService.getRevenueRecords();
            System.out.println(gson.toJson(records));
            
            System.out.println("\nBackend query verification completed successfully!");

        } catch (Exception e) {
            System.err.println("\nExecution failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Close MongoDB Connection Client safely
            DatabaseConfig.closeConnection();
            System.out.println("\n=================================================");
        }
    }
}
