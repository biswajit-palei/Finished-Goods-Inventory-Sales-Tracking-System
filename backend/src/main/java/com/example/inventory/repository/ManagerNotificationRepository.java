package com.example.inventory.repository;

import com.example.inventory.entity.ManagerNotification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManagerNotificationRepository extends JpaRepository<ManagerNotification, Long> {
    List<ManagerNotification> findTop25ByOrderByCreatedAtDesc();
}
