package com.library.controller;

import com.library.demo.DemoCatalog;
import com.library.demo.DemoMode;
import com.library.security.LibraryUserDetails;
import com.library.service.FineService;
import java.math.BigDecimal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudentFineController {

    private final FineService fineService;
    private final DemoCatalog demoCatalog;

    public StudentFineController(FineService fineService, DemoCatalog demoCatalog) {
        this.fineService = fineService;
        this.demoCatalog = demoCatalog;
    }

    @GetMapping("/student/fines")
    public String studentFines(@AuthenticationPrincipal LibraryUserDetails principal, Model model) {
        var fines =
                DemoMode.isDemo(principal)
                        ? demoCatalog.finesForStudent()
                        : fineService.listFinesForStudent(principal.getUserId());
        BigDecimal outstandingTotal =
                fines.stream()
                        .filter(f -> f.getStatus().name().equals("UNPAID"))
                        .map(f -> f.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("fines", fines);
        model.addAttribute("outstandingTotal", outstandingTotal);
        return "student/fines";
    }
}
