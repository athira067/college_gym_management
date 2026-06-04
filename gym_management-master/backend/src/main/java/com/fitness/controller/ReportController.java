package com.fitness.controller;

import com.fitness.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/members")
    public List<Map<String, Object>> getMemberReport() {
        return reportService.getMemberReport();
    }
}
