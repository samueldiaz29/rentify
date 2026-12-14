package com.inmuebles.inmuebles_api.controller;

import com.inmuebles.inmuebles_api.dto.DashboardResponse;
import com.inmuebles.inmuebles_api.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponse get(@RequestParam(required = false) YearMonth period) {
        return dashboardService.getDashboard(period == null ? YearMonth.now() : period);
    }
}
