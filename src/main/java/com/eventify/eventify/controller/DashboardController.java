
package com.eventify.eventify.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/participant/dashboard")
    public String participantDashboard() {
        return "participant/dashboard";
    }

    @GetMapping("/organizer/dashboard")
    public String organizerDashboard() {
        return "organizer/dashboard";
    }
}
