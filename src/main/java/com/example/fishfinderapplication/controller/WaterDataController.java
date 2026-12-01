package com.example.fishfinderapplication.controller;

import com.example.fishfinderapplication.client.UsgsResponse;
import com.example.fishfinderapplication.service.WaterDataService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/water-data")
public class WaterDataController {

    private final WaterDataService waterDataService;

    public WaterDataController(WaterDataService waterDataService) {
        this.waterDataService = waterDataService;
    }

    @GetMapping
    public UsgsResponse getWaterData(
            @RequestParam(defaultValue = "USGS-01473900") String siteId,
            @RequestParam(defaultValue = "00010") String parameterCode,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return waterDataService.getContinuousValues(siteId, parameterCode, limit);
    }

}
