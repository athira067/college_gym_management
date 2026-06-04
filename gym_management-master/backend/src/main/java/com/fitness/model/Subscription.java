package com.fitness.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "subscriptions")
public class Subscription {
    @Id
    private String id;
    private String memberId;
    private String memberName;
    private String registrationId;
    private String role;
    private String planName;       // "Annual Plan", "Monthly Plan"
    private String serviceType;    // "Personal Training", "Gym Access", "Weight Loss", "Yoga"
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalVisits;
    private String paymentStatus;  // "Paid", "Pending", "Overdue"
    private double amountPaid;
}
