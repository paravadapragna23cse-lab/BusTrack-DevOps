package com.bustrack.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BusController {
    @GetMapping("/api/status")
    public String status() {
        return "BusTrack Application is Running Successfully!";
    }
}
