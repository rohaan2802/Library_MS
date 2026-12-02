package com.library.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cheap liveness endpoint for SnapDeploy / load balancers.
 * Does not touch the database so free-tier health probes stay fast.
 */
@RestController
public class HealthController {

    @GetMapping({"/health", "/healthz"})
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
