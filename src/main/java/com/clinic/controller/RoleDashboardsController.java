package com.clinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RoleDashboardsController {

    @GetMapping("/receptionist/dashboard")
    public String recepDash() { return "common_pages/generic-dash"; }

    @GetMapping("/physician/dashboard")
    public String physDash() { return "common_pages/generic-dash"; }

    @GetMapping("/nurse/dashboard")
    public String nurseDash() { return "common_pages/generic-dash"; }

    @GetMapping("/billing/dashboard")
    public String billingDash() { return "common_pages/generic-dash"; }

    @GetMapping("/pharmacist/dashboard")
    public String pharmaDash() { return "common_pages/generic-dash"; }
}