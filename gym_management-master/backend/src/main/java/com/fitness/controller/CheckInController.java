package com.fitness.controller;

import com.fitness.model.CheckInRecord;
import com.fitness.service.CheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;

    @PostMapping("/checkin")
    public ResponseEntity<Map<String, Object>> handleCheckIn(@RequestBody Map<String, String> request) {
        String memberId = request.get("memberId");
        String action = request.get("action");

        Map<String, Object> response = new HashMap<>();

        if (memberId == null || memberId.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Member ID is required");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            if ("IN".equalsIgnoreCase(action)) {
                CheckInRecord record = checkInService.checkIn(memberId);
                response.put("success", true);
                response.put("message", "Checked in member " + memberId + " successfully.");
                response.put("data", record);
            } else if ("OUT".equalsIgnoreCase(action)) {
                CheckInRecord record = checkInService.checkOut(memberId);
                response.put("success", true);
                response.put("message", "Checked out member " + memberId + " successfully.");
                response.put("data", record);
            } else {
                response.put("success", false);
                response.put("message", "Invalid action. Use 'IN' or 'OUT'.");
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
