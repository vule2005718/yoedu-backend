package com.yoedu.backend.report;

import com.yoedu.backend.report.dto.DashboardSummaryResponse;
import com.yoedu.backend.report.dto.MonthlyRevenueResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public DashboardSummaryResponse getDashboard() {
        return dashboardService.getSummary();
    }

    @GetMapping("/revenue")
    public List<MonthlyRevenueResponse> getRevenue(
            @RequestParam(required = false) Integer year) {
        int selectedYear = year == null ? java.time.Year.now().getValue() : year;
        return dashboardService.getMonthlyRevenue(selectedYear);
    }
}
