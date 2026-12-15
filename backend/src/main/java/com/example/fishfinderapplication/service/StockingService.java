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

    /**
     * Creates the service.
     *
     * @param stockingClient the client used to call the trout stocking site
     */
    public StockingService(StockingClient stockingClient) {
        this.stockingClient = stockingClient;
    }

    /**
     * Returns trout stockings for a county, using the cached result when available.
     *
     * @param county    the county name, e.g. "Montgomery"
     * @param startDate the start of the range (yyyy-MM-dd), or "" to leave it open
     * @param endDate   the end of the range (yyyy-MM-dd), or "" to leave it open
     * @return the matching stockings
     */
    @Cacheable("stockings")
    public List<StockingResponse> getStockings(String county, String startDate, String endDate) {
        return stockingClient.getStockings(county, startDate, endDate);
    }
}
