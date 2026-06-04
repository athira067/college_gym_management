package com.fitness.service;

import com.fitness.model.Subscription;
import com.fitness.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    public List<Map<String, Object>> getMemberReport() {
        return subscriptionRepository.findAll().stream()
                .map(sub -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("memberId", sub.getMemberId());
                    row.put("memberName", sub.getMemberName());
                    row.put("registrationId", sub.getRegistrationId());
                    row.put("role", sub.getRole());
                    row.put("planName", sub.getPlanName());
                    row.put("serviceType", sub.getServiceType());
                    row.put("startDate", sub.getStartDate() != null ? sub.getStartDate().format(DATE_FORMATTER) : "");
                    row.put("endDate", sub.getEndDate() != null ? sub.getEndDate().format(DATE_FORMATTER) : "");
                    row.put("totalVisits", sub.getTotalVisits());
                    row.put("paymentStatus", sub.getPaymentStatus());
                    row.put("amountPaid", sub.getAmountPaid());
                    return row;
                })
                .collect(Collectors.toList());
    }
}
