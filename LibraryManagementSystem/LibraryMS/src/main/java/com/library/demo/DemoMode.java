package com.library.demo;

import com.library.security.LibraryUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

public final class DemoMode {

    public static final String WRITE_BLOCKED =
            "Demo mode: sample data is read-only and is not saved to the database.";

    private DemoMode() {}

    public static boolean isDemo(LibraryUserDetails principal) {
        return principal != null && principal.isDemo();
    }

    public static boolean currentIsDemo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LibraryUserDetails details)) {
            return false;
        }
        return details.isDemo();
    }

    public static boolean blockWrite(LibraryUserDetails principal, RedirectAttributes redirectAttributes) {
        if (!isDemo(principal)) {
            return false;
        }
        redirectAttributes.addFlashAttribute("flashWarn", WRITE_BLOCKED);
        return true;
    }
}
