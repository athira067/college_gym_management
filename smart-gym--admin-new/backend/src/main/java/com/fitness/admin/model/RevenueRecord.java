package com.fitness.admin.model;

public class RevenueRecord {
    private String id;
    private String userName;
    private String userId;
    private String role; // Student or Staff
    private String serviceName;
    private String paymentType; // Cash or UPI
    private String paymentDate;
    private String paymentStatus; // Paid or Unpaid
    private double amount;

    public RevenueRecord() {}

    public RevenueRecord(String id, String userName, String userId, String role, String serviceName,
                         String paymentType, String paymentDate, String paymentStatus, double amount) {
        this.id = id;
        this.userName = userName;
        this.userId = userId;
        this.role = role;
        this.serviceName = serviceName;
        this.paymentType = paymentType;
        this.paymentDate = paymentDate;
        this.paymentStatus = paymentStatus;
        this.amount = amount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
