package com.example.fishfinderapplication.controller;

import com.example.fishfinderapplication.model.WaterDataResponse;
import com.example.fishfinderapplication.service.WaterDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Try it: GET http://localhost:8080/api/water-data
 *     or: GET http://localhost:8080/api/water-data?siteId=USGS-05124000&parameterCode=00010&limit=5
 *
 * Parameter code 00010 = water temperature (degC).
 */
@RestController
@RequestMapping("/api/water-data")
public class WaterDataController {

    private final WaterDataService waterDataService;

    public WaterDataController(WaterDataService waterDataService) {
        this.waterDataService = waterDataService;
    }

    @GetMapping
    public WaterDataResponse getWaterData(
            @RequestParam(defaultValue = "USGS-01473900") String siteId,
            @RequestParam(defaultValue = "00010") String parameterCode,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return waterDataService.getContinuousValues(siteId, parameterCode, limit);
    }

}
