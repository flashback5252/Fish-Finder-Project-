package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.UsgsClient;
import com.example.fishfinderapplication.client.UsgsResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Fetches USGS water readings, caching results per site, parameter and limit.
 */
@Service
public class WaterDataService {

    private final UsgsClient usgsClient;

    public WaterDataService(UsgsClient usgsClient) {
        this.usgsClient = usgsClient;
    }

    @Cacheable("waterData")
    public UsgsResponse getContinuousValues(String monitoringLocationId, String parameterCode, int limit) {
        return usgsClient.getContinuousValues(monitoringLocationId, parameterCode, limit);
    }
}
