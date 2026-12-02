package com.library.demo;

import com.library.security.LibraryUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class DemoModelAdvice {

    @ModelAttribute("demoMode")
    public boolean demoMode(@AuthenticationPrincipal LibraryUserDetails principal) {
        return DemoMode.isDemo(principal);
    }
}
