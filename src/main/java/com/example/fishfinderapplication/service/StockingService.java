package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.StockingClient;
import com.example.fishfinderapplication.client.StockingResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Fetches trout stockings, caching results per county and date range.
 */
@Service
public class StockingService {

    private final StockingClient stockingClient;

    public StockingService(StockingClient stockingClient) {
        this.stockingClient = stockingClient;
    }

    @Cacheable("stockings")
    public List<StockingResponse> getStockings(String county, String startDate, String endDate) {
        return stockingClient.getStockings(county, startDate, endDate);
    }
}
