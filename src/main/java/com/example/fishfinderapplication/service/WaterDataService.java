package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.UsgsClient;
import com.example.fishfinderapplication.client.UsgsResponse;
import org.springframework.stereotype.Service;

@Service
public class WaterDataService {

    private final UsgsClient usgsClient;

    public WaterDataService(UsgsClient usgsClient) {
        this.usgsClient = usgsClient;
    }

    public UsgsResponse getContinuousValues(String monitoringLocationId, String parameterCode, int limit) {
        return usgsClient.getContinuousValues(monitoringLocationId, parameterCode, limit);
    }
}
