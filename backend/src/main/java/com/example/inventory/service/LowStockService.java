package com.example.inventory.service;

import com.example.inventory.entity.FinishedGood;
import com.example.inventory.entity.ManagerNotification;
import com.example.inventory.event.SaleCompletedEvent;
import com.example.inventory.repository.FinishedGoodRepository;
import com.example.inventory.repository.ManagerNotificationRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class LowStockService {
    private final FinishedGoodRepository finishedGoodRepository;
    private final ManagerNotificationRepository notificationRepository;
    private final List<ManagerNotificationGateway> notificationGateways;

    public LowStockService(
            FinishedGoodRepository finishedGoodRepository,
            ManagerNotificationRepository notificationRepository,
            List<ManagerNotificationGateway> notificationGateways
    ) {
        this.finishedGoodRepository = finishedGoodRepository;
        this.notificationRepository = notificationRepository;
        this.notificationGateways = notificationGateways;
    }

    @Async
    @Transactional
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void checkThresholds(SaleCompletedEvent event) {
        List<FinishedGood> goods = finishedGoodRepository.findByIdIn(event.finishedGoodIds());
        for (FinishedGood good : goods) {
            boolean lowStock = good.getAvailableStock() <= good.getReorderThreshold();
            if (lowStock && !good.isLowStockFlag()) {
                good.setLowStockFlag(true);
                String message = "%s is below threshold: %d available, threshold %d".formatted(
                        good.getName(),
                        good.getAvailableStock(),
                        good.getReorderThreshold()
                );
                notificationRepository.save(new ManagerNotification(good.getId(), message));
                notificationGateways.forEach(gateway -> gateway.sendLowStockAlert(good, message));
            } else if (!lowStock && good.isLowStockFlag()) {
                good.setLowStockFlag(false);
            }
        }
    }
}
