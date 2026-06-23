package com.example.inventory.service;

import com.example.inventory.dto.SalesOrderRequest;
import com.example.inventory.entity.FinishedGood;
import com.example.inventory.entity.SalesOrder;
import com.example.inventory.entity.SalesOrderLine;
import com.example.inventory.event.SaleCompletedEvent;
import com.example.inventory.exception.InsufficientStockException;
import com.example.inventory.repository.FinishedGoodRepository;
import com.example.inventory.repository.SalesOrderRepository;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class SalesOrderService {
    private final FinishedGoodRepository finishedGoodRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public SalesOrderService(
            FinishedGoodRepository finishedGoodRepository,
            SalesOrderRepository salesOrderRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.finishedGoodRepository = finishedGoodRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public SalesOrder create(SalesOrderRequest request) {
        Set<Long> ids = request.items().stream()
                .map(SalesOrderRequest.LineRequest::finishedGoodId)
                .collect(Collectors.toSet());
        Map<Long, FinishedGood> goodsById = finishedGoodRepository.findByIdIn(ids).stream()
                .collect(Collectors.toMap(FinishedGood::getId, Function.identity()));

        SalesOrder order = new SalesOrder();
        order.setCustomerName(request.customerName());

        for (SalesOrderRequest.LineRequest item : request.items()) {
            FinishedGood good = goodsById.get(item.finishedGoodId());
            if (good == null) {
                throw new IllegalArgumentException("Finished good not found: " + item.finishedGoodId());
            }

            int updatedRows = finishedGoodRepository.deductIfAvailable(item.finishedGoodId(), item.quantity());
            if (updatedRows != 1) {
                throw new InsufficientStockException(item.finishedGoodId());
            }

            SalesOrderLine line = new SalesOrderLine();
            line.setFinishedGood(good);
            line.setQuantity(item.quantity());
            order.addLine(line);
        }

        SalesOrder saved = salesOrderRepository.save(order);
        eventPublisher.publishEvent(new SaleCompletedEvent(saved.getId(), new HashSet<>(ids)));
        return saved;
    }
}
