package com.library.controller;

import com.library.demo.DemoCatalog;
import com.library.demo.DemoMode;
import com.library.entity.BorrowRecord;
import com.library.exception.BusinessRuleException;
import com.library.messages.UserFacingMessages;
import com.library.security.LibraryUserDetails;
import com.library.service.BorrowRequestService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BorrowRequestController {

    private final BorrowRequestService borrowRequestService;
    private final DemoCatalog demoCatalog;

    public BorrowRequestController(BorrowRequestService borrowRequestService, DemoCatalog demoCatalog) {
        this.borrowRequestService = borrowRequestService;
        this.demoCatalog = demoCatalog;
    }

    @GetMapping("/librarian/borrow-requests")
    public String pendingForLibrarian(
            @AuthenticationPrincipal LibraryUserDetails principal, Model model) {
        model.addAttribute(
                "pendingRequests",
                DemoMode.isDemo(principal)
                        ? demoCatalog.pendingLibrarianRequests()
                        : borrowRequestService.listPendingForLibrarian());
        return "librarian/borrow-requests";
    }

    @PostMapping("/librarian/borrow-requests/{requestId}/approve")
    public String approve(
            @PathVariable String requestId,
            @AuthenticationPrincipal LibraryUserDetails principal,
            RedirectAttributes redirectAttributes) {
        if (DemoMode.blockWrite(principal, redirectAttributes)) {
            return "redirect:/librarian/borrow-requests";
        }
        try {
            BorrowRecord record = borrowRequestService.approve(requestId, principal.getUserId(), null);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Borrow request approved. Due date set to " + record.getDueDate() + ".");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("flashError", UserFacingMessages.orGeneric(ex.getMessage()));
        }
        return "redirect:/librarian/borrow-requests";
    }

    @PostMapping("/librarian/borrow-requests/{requestId}/reject")
    public String reject(
            @PathVariable String requestId,
            @AuthenticationPrincipal LibraryUserDetails principal,
            RedirectAttributes redirectAttributes) {
        if (DemoMode.blockWrite(principal, redirectAttributes)) {
            return "redirect:/librarian/borrow-requests";
        }
        try {
            borrowRequestService.reject(requestId, principal.getUserId());
            redirectAttributes.addFlashAttribute("flashSuccess", "Borrow request rejected.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("flashError", UserFacingMessages.orGeneric(ex.getMessage()));
        }
        return "redirect:/librarian/borrow-requests";
    }

    @GetMapping("/student/borrow-requests")
    public String studentRequests(
            @AuthenticationPrincipal LibraryUserDetails principal,
            Model model,
            HttpServletResponse response) {
        applyNoStore(response);
        model.addAttribute(
                "requests",
                DemoMode.isDemo(principal)
                        ? demoCatalog.studentRequests()
                        : borrowRequestService.listForStudent(principal.getUserId()));
        return "student/borrow-requests";
    }

    @PostMapping("/student/borrow-requests/{requestId}/cancel")
    public String cancelByStudent(
            @PathVariable String requestId,
            @AuthenticationPrincipal LibraryUserDetails principal,
            RedirectAttributes redirectAttributes) {
        if (DemoMode.blockWrite(principal, redirectAttributes)) {
            return "redirect:/student/borrow-requests";
        }
        try {
            borrowRequestService.cancelByStudent(requestId, principal.getUserId());
            redirectAttributes.addFlashAttribute("flashSuccess", "Borrow request cancelled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("flashError", UserFacingMessages.orGeneric(ex.getMessage()));
        }
        return "redirect:/student/borrow-requests";
    }

    private static void applyNoStore(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }
}
