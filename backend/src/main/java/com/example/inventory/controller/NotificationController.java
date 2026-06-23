package com.example.inventory.controller;

import com.example.inventory.dto.NotificationDto;
import com.example.inventory.repository.ManagerNotificationRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final ManagerNotificationRepository repository;

    public NotificationController(ManagerNotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<NotificationDto> list() {
        return repository.findTop25ByOrderByCreatedAtDesc().stream()
                .map(NotificationDto::from)
                .toList();
    }
}
