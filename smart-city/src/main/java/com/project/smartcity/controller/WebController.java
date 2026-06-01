package com.project.smartcity.controller;

import com.project.smartcity.service.TrafficDataService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    private final TrafficDataService trafficDataService;

    public WebController(TrafficDataService trafficDataService) {
        this.trafficDataService = trafficDataService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("recentData", trafficDataService.getRecentTrafficData());
        return "index";
    }
}
