package com.Kesavan.Affordmed.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.Kesavan.Affordmed.service.NotificationService;

@RestController
@RequestMapping("/api")
public class NotificationController {

    @Autowired
    private NotificationService service;

    @GetMapping("/notifications")
    public String getAllNotifications() {
        return service.getNotifications();
    }
}
