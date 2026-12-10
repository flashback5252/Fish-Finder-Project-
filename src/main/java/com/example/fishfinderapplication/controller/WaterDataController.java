package com.example.fishfinderapplication.controller;

import com.example.fishfinderapplication.client.UsgsResponse;
import com.example.fishfinderapplication.model.WaterBody;
import com.example.fishfinderapplication.service.WaterDataService;
import com.example.fishfinderapplication.service.WaterCatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoint for USGS stream gauge readings.
 */
@RestController
@RequestMapping("/api/water-data")
public class WaterDataController {

    private final WaterDataService waterDataService;

    public WaterDataController(WaterDataService waterDataService) {
        this.waterDataService = waterDataService;
    }

    /** GET /api/water-data?siteId=&parameterCode=&limit= (parameterCode defaults to "00010" = water temperature). */
    @GetMapping
    public UsgsResponse getWaterData(
            @RequestParam(defaultValue = "USGS-01473900") String siteId,
            @RequestParam(defaultValue = "00010") String parameterCode,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return waterDataService.getContinuousValues(siteId, parameterCode, limit);
    }
    // Controller: just pulls params from the URL and hands off
    @GetMapping("/api/waters/nearby")
    public List<WaterBody> findNearby(@RequestParam double lat,
                                  @RequestParam double lon,
                                  @RequestParam(defaultValue = "25") double radiusMiles) {
        return waterCatalogService.findNearby(lat, lon, radiusMiles);
    }
}
