package com.fitness.admin.model;

import java.util.Map;

public class DashboardStats {
    private int totalMembers;
    private int activeSubscriptions;
    private double monthlyRevenue;
    private int totalCheckIns;
    private Map<String, Double> memberTypeDistribution; // e.g., "Students" -> 70.0, "Staff" -> 30.0
    private Map<String, Integer> subscriptionTypes;     // e.g., "Monthly" -> 400, "Annual" -> 600

    public DashboardStats() {}

    public DashboardStats(int totalMembers, int activeSubscriptions, double monthlyRevenue, int totalCheckIns,
                          Map<String, Double> memberTypeDistribution, Map<String, Integer> subscriptionTypes) {
        this.totalMembers = totalMembers;
        this.activeSubscriptions = activeSubscriptions;
        this.monthlyRevenue = monthlyRevenue;
        this.totalCheckIns = totalCheckIns;
        this.memberTypeDistribution = memberTypeDistribution;
        this.subscriptionTypes = subscriptionTypes;
    }

    public int getTotalMembers() { return totalMembers; }
    public void setTotalMembers(int totalMembers) { this.totalMembers = totalMembers; }

    public int getActiveSubscriptions() { return activeSubscriptions; }
    public void setActiveSubscriptions(int activeSubscriptions) { this.activeSubscriptions = activeSubscriptions; }

    public double getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(double monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public int getTotalCheckIns() { return totalCheckIns; }
    public void setTotalCheckIns(int totalCheckIns) { this.totalCheckIns = totalCheckIns; }

    public Map<String, Double> getMemberTypeDistribution() { return memberTypeDistribution; }
    public void setMemberTypeDistribution(Map<String, Double> memberTypeDistribution) { this.memberTypeDistribution = memberTypeDistribution; }

    public Map<String, Integer> getSubscriptionTypes() { return subscriptionTypes; }
    public void setSubscriptionTypes(Map<String, Integer> subscriptionTypes) { this.subscriptionTypes = subscriptionTypes; }
}
