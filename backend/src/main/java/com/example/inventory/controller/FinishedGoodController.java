package com.example.inventory.controller;

import com.example.inventory.dto.FinishedGoodDto;
import com.example.inventory.dto.FinishedGoodRequest;
import com.example.inventory.entity.FinishedGood;
import com.example.inventory.repository.FinishedGoodRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finished-goods")
public class FinishedGoodController {
    private final FinishedGoodRepository repository;

    public FinishedGoodController(FinishedGoodRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<FinishedGoodDto> list() {
        return repository.findAll().stream().map(FinishedGoodDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FinishedGoodDto create(@Valid @RequestBody FinishedGoodRequest request) {
        FinishedGood good = new FinishedGood();
        good.setSku(request.sku().trim().toUpperCase());
        good.setName(request.name().trim());
        good.setAvailableStock(request.availableStock());
        good.setReorderThreshold(request.reorderThreshold());
        good.setLowStockFlag(request.availableStock() <= request.reorderThreshold());
        return FinishedGoodDto.from(repository.save(good));
    }
}
