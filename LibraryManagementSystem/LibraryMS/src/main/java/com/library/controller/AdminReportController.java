package com.library.controller;

import com.library.demo.DemoCatalog;
import com.library.demo.DemoMode;
import com.library.security.LibraryUserDetails;
import com.library.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final ReportService reportService;
    private final DemoCatalog demoCatalog;

    public AdminReportController(ReportService reportService, DemoCatalog demoCatalog) {
        this.reportService = reportService;
        this.demoCatalog = demoCatalog;
    }

    @GetMapping("/overdue")
    public String overdue(
            @AuthenticationPrincipal LibraryUserDetails principal,
            Model model,
            HttpServletResponse response) {
        applyNoStore(response);
        model.addAttribute(
                "overdueLoans",
                DemoMode.isDemo(principal) ? demoCatalog.overdueLoans() : reportService.getOverdueLoans());
        return "admin/reports-overdue";
    }

    @GetMapping("/issued")
    public String issued(
            @AuthenticationPrincipal LibraryUserDetails principal,
            Model model,
            HttpServletResponse response) {
        applyNoStore(response);
        model.addAttribute(
                "activeLoans",
                DemoMode.isDemo(principal) ? demoCatalog.activeLoans() : reportService.getActiveLoans());
        return "admin/reports-issued";
    }

    @GetMapping("/fines")
    public String fines(
            @AuthenticationPrincipal LibraryUserDetails principal,
            Model model,
            HttpServletResponse response) {
        applyNoStore(response);
        model.addAttribute(
                "fineReport",
                DemoMode.isDemo(principal) ? demoCatalog.fineReport() : reportService.getFineReport());
        return "admin/reports-fines";
    }

    @GetMapping("/activity")
    public String activity(
            @AuthenticationPrincipal LibraryUserDetails principal,
            Model model,
            HttpServletResponse response) {
        applyNoStore(response);
        model.addAttribute(
                "activityReport",
                DemoMode.isDemo(principal)
                        ? demoCatalog.activityReport()
                        : reportService.getActivityReport());
        return "admin/reports-activity";
    }

    private static void applyNoStore(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }
}
