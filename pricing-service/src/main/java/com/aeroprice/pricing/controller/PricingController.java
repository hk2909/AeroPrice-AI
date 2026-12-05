
package com.aeroprice.pricing.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/pricing")
public class PricingController {

    @GetMapping("/status")
    public ServiceStatus getStatus() {
        return new ServiceStatus(
                "AeroPrice AI",
                "Pricing Service",
                "RUNNING",
                Instant.now()
        );
    }

    public record ServiceStatus(
            String application,
            String service,
            String status,
            Instant timestamp
    ) {}
}
