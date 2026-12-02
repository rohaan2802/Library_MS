package com.library.controller;

import com.library.demo.DemoCatalog;
import com.library.demo.DemoMode;
import com.library.exception.BusinessRuleException;
import com.library.messages.UserFacingMessages;
import com.library.security.LibraryUserDetails;
import com.library.service.RenewalService;
import java.util.HashMap;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentLoanController {

    private final RenewalService renewalService;
    private final DemoCatalog demoCatalog;

    public StudentLoanController(RenewalService renewalService, DemoCatalog demoCatalog) {
        this.renewalService = renewalService;
        this.demoCatalog = demoCatalog;
    }

    @GetMapping("/student/my-loans")
    public String myLoans(@AuthenticationPrincipal LibraryUserDetails principal, Model model) {
        if (DemoMode.isDemo(principal)) {
            var activeLoans = demoCatalog.activeLoans();
            var canRenewMap = new HashMap<String, Boolean>();
            var renewOptionsMap = new HashMap<String, List<Integer>>();
            var renewBlockReasonMap = new HashMap<String, String>();
            for (var loan : activeLoans) {
                boolean canRenew = loan.getRenewCount() < 3;
                canRenewMap.put(loan.getRecordId(), canRenew);
                renewOptionsMap.put(loan.getRecordId(), List.of(7, 14));
                renewBlockReasonMap.put(
                        loan.getRecordId(), canRenew ? null : "Demo loan reached the renewal limit.");
            }
            model.addAttribute("activeLoans", activeLoans);
            model.addAttribute("canRenewMap", canRenewMap);
            model.addAttribute("renewOptionsMap", renewOptionsMap);
            model.addAttribute("renewBlockReasonMap", renewBlockReasonMap);
            model.addAttribute("maxRenewals", 3);
            return "student/my-loans";
        }

        var activeLoans = renewalService.listActiveLoansForStudent(principal.getUserId());
        var canRenewMap = new HashMap<String, Boolean>();
        var renewOptionsMap = new HashMap<String, List<Integer>>();
        var renewBlockReasonMap = new HashMap<String, String>();
        for (var loan : activeLoans) {
            String blockReason = renewalService.renewBlockReason(loan, principal.getUserId());
            canRenewMap.put(loan.getRecordId(), blockReason == null);
            renewOptionsMap.put(loan.getRecordId(), renewalService.allowedRenewDurations(loan));
            renewBlockReasonMap.put(loan.getRecordId(), blockReason);
        }
        model.addAttribute("activeLoans", activeLoans);
        model.addAttribute("canRenewMap", canRenewMap);
        model.addAttribute("renewOptionsMap", renewOptionsMap);
        model.addAttribute("renewBlockReasonMap", renewBlockReasonMap);
        model.addAttribute("maxRenewals", renewalService.getMaxRenewals());
        return "student/my-loans";
    }

    @PostMapping("/student/my-loans/{recordId}/renew")
    public String renewLoan(
            @PathVariable String recordId,
            @RequestParam(name = "durationDays", defaultValue = "14") Integer durationDays,
            @AuthenticationPrincipal LibraryUserDetails principal,
            RedirectAttributes redirectAttributes) {
        if (DemoMode.blockWrite(principal, redirectAttributes)) {
            return "redirect:/student/my-loans";
        }
        try {
            var record = renewalService.renewLoan(recordId, principal.getUserId(), durationDays);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess", "Loan renewed! New due date: " + record.getDueDate() + ".");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute(
                    "flashError", UserFacingMessages.orGeneric(ex.getMessage()));
        }
        return "redirect:/student/my-loans";
    }
}
