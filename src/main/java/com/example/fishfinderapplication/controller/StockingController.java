package com.example.fishfinderapplication.controller;

import com.example.fishfinderapplication.client.StockingResponse;
import com.example.fishfinderapplication.service.StockingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoint for PA trout stocking events.
 */
@RestController
@RequestMapping("/api/stocking")
public class StockingController {

    private final StockingService stockingService;

    public StockingController(StockingService stockingService) {
        this.stockingService = stockingService;
    }

    /** GET /api/stocking?county=&startDate=&endDate= (dates are yyyy-MM-dd; blank means open-ended). */
    @GetMapping
    public List<StockingResponse> getStockings(
            @RequestParam(defaultValue = "Montgomery") String county,
            @RequestParam(defaultValue = "") String startDate,
            @RequestParam(defaultValue = "") String endDate
    ) {
        return stockingService.getStockings(county, startDate, endDate);
    }

}
