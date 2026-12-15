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

    /**
     * Creates the controller.
     *
     * @param waterDataService the service that fetches USGS readings
     */
    public WaterDataController(WaterDataService waterDataService) {
        this.waterDataService = waterDataService;
    }

    /**
     * {@code GET /api/water-data?siteId=&parameterCode=&limit=} (parameterCode defaults to "00010" = water temperature).
     *
     * @param siteId        the USGS site ID (default: USGS-01473900)
     * @param parameterCode the USGS parameter code (default: 00010)
     * @param limit         the maximum number of readings to return (default: 10)
     * @return the USGS readings
     */
    @GetMapping
    public UsgsResponse getWaterData(
            @RequestParam(defaultValue = "USGS-01473900") String siteId,
            @RequestParam(defaultValue = "00010") String parameterCode,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return waterDataService.getContinuousValues(siteId, parameterCode, limit);
    }

}
