package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.WaterDataClient;
import com.example.fishfinderapplication.model.WaterDataResponse;
import org.springframework.stereotype.Service;

@Service
public class WaterDataService {

    private final WaterDataClient waterDataClient;

    public WaterDataService(WaterDataClient waterDataClient) {
        this.waterDataClient = waterDataClient;
    }

    public WaterDataResponse getContinuousValues(String monitoringLocationId, String parameterCode, int limit) {
        return waterDataClient.getContinuousValues(monitoringLocationId, parameterCode, limit);
    }
}
