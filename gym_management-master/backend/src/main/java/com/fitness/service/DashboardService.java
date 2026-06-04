package com.fitness.service;

import com.fitness.model.CheckInRecord;
import com.fitness.repository.CheckInRecordRepository;
import com.fitness.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private CheckInRecordRepository checkInRecordRepository;

    public Map<String, Object> getStats() {
        long totalMembers = memberRepository.count();

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        List<CheckInRecord> todayRecords = checkInRecordRepository.findAll().stream()
                .filter(r -> r.getInTime().isAfter(startOfDay))
                .collect(Collectors.toList());

        long todayCheckins = todayRecords.size();
        
        long currentlyInside = todayRecords.stream()
                .filter(r -> "Inside".equals(r.getStatus()))
                .count();

        long overdueMembers = todayRecords.stream()
                .filter(r -> "Inside".equals(r.getStatus()) && r.getExpectedOut().isBefore(LocalDateTime.now()))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMembers", totalMembers);
        stats.put("todayCheckins", todayCheckins);
        stats.put("currentlyInside", currentlyInside);
        stats.put("overdueMembers", overdueMembers);

        return stats;
    }

    public List<Map<String, Object>> getActivities() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        // Fetch check-ins for today and sort by inTime desc
        return checkInRecordRepository.findAll().stream()
                .filter(r -> r.getInTime().isAfter(startOfDay))
                .sorted((r1, r2) -> r2.getInTime().compareTo(r1.getInTime()))
                .map(r -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("memberId", r.getRegistrationId() != null ? r.getRegistrationId() : r.getMemberId());
                    item.put("memberName", r.getMemberName());
                    item.put("role", r.getRole());
                    item.put("inTime", r.getInTime().format(timeFormatter));
                    item.put("expectedOut", r.getExpectedOut().format(timeFormatter));
                    item.put("status", r.getStatus());

                    // Calculate duration
                    LocalDateTime endTime = "Checked Out".equals(r.getStatus()) && r.getOutTime() != null 
                            ? r.getOutTime() 
                            : LocalDateTime.now();
                    Duration duration = Duration.between(r.getInTime(), endTime);
                    long hours = duration.toHours();
                    long minutes = duration.toMinutes() % 60;
                    item.put("duration", hours + "h " + minutes + "m");

                    return item;
                })
                .collect(Collectors.toList());
    }
}
