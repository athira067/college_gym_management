package com.fitness.admin.model;

public class ServicePlan {
    private String id;
    private String serviceName;
    private String category;
    private double studentPrice;
    private double staffPrice;
    private String status;

    public ServicePlan() {}

    public ServicePlan(String id, String serviceName, String category, double studentPrice, double staffPrice, String status) {
        this.id = id;
        this.serviceName = serviceName;
        this.category = category;
        this.studentPrice = studentPrice;
        this.staffPrice = staffPrice;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getStudentPrice() { return studentPrice; }
    public void setStudentPrice(double studentPrice) { this.studentPrice = studentPrice; }

    public double getStaffPrice() { return staffPrice; }
    public void setStaffPrice(double staffPrice) { this.staffPrice = staffPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
