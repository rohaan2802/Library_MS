package com.library.controller;

import com.library.demo.DemoCatalog;
import com.library.demo.DemoMode;
import com.library.exception.BusinessRuleException;
import com.library.messages.UserFacingMessages;
import com.library.security.LibraryUserDetails;
import com.library.service.ReservationService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LibrarianReservationController {

    private final ReservationService reservationService;
    private final DemoCatalog demoCatalog;

    public LibrarianReservationController(ReservationService reservationService, DemoCatalog demoCatalog) {
        this.reservationService = reservationService;
        this.demoCatalog = demoCatalog;
    }

    @GetMapping("/librarian/reservations")
    public String listReservations(
            @RequestParam(name = "filter", defaultValue = "ready") String filter,
            @AuthenticationPrincipal LibraryUserDetails principal,
            Model model) {
        String normalizedFilter = filter == null ? "ready" : filter.toLowerCase();
        if (!"all".equals(normalizedFilter) && !"expired".equals(normalizedFilter)) {
            normalizedFilter = "ready";
        }
        if (DemoMode.isDemo(principal)) {
            model.addAttribute("reservations", demoCatalog.reservationsByFilter(normalizedFilter));
        } else {
            model.addAttribute(
                    "reservations",
                    "all".equals(normalizedFilter)
                            ? reservationService.listAll()
                            : "expired".equals(normalizedFilter)
                                    ? reservationService.listExpired()
                                    : reservationService.listReady());
        }
        model.addAttribute("filter", normalizedFilter);
        return "librarian/reservations";
    }

    @PostMapping("/librarian/reservations/{id}/fulfill")
    public String fulfill(
            @PathVariable("id") String reservationId,
            @AuthenticationPrincipal LibraryUserDetails principal,
            RedirectAttributes redirectAttributes) {
        if (DemoMode.blockWrite(principal, redirectAttributes)) {
            return "redirect:/librarian/reservations";
        }
        try {
            reservationService.markFulfilled(reservationId, principal.getUserId());
            redirectAttributes.addFlashAttribute("flashSuccess", "Reservation marked as fulfilled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute(
                    "flashError", UserFacingMessages.orGeneric(ex.getMessage()));
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute(
                    "flashError",
                    "Reservation could not be fulfilled right now due to a data conflict. Please refresh and try again.");
        }
        return "redirect:/librarian/reservations";
    }

    @PostMapping("/librarian/reservations/{id}/cancel")
    public String cancel(
            @PathVariable("id") String reservationId,
            @AuthenticationPrincipal LibraryUserDetails principal,
            RedirectAttributes redirectAttributes) {
        if (DemoMode.blockWrite(principal, redirectAttributes)) {
            return "redirect:/librarian/reservations";
        }
        try {
            reservationService.cancelByLibrarian(reservationId);
            redirectAttributes.addFlashAttribute("flashSuccess", "Reservation cancelled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute(
                    "flashError", UserFacingMessages.orGeneric(ex.getMessage()));
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute(
                    "flashError",
                    "Reservation could not be cancelled right now due to a data conflict. Please refresh and try again.");
        }
        return "redirect:/librarian/reservations";
    }
}
