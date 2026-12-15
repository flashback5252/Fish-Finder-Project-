package com.example.fishfinderapplication.controller;

import com.example.fishfinderapplication.model.WaterBody;
import com.example.fishfinderapplication.service.WaterCatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing water body catalog endpoints.
 * Provides endpoints for retrieving stocked trout parking/access pins in Montgomery County.
 */
@RestController
@RequestMapping("/api/waters")
public class WaterCatalogController {

    private final WaterCatalogService waterCatalogService;

    /**
     * Constructs a new WaterCatalogController with the specified service.
     *
     * @param waterCatalogService the service for water catalog operations
     */
    public WaterCatalogController(WaterCatalogService waterCatalogService) {
        this.waterCatalogService = waterCatalogService;
    }

    /**
     * Retrieves all water bodies in the catalog.
     * GET /api/waters — returns all stocked trout parking/access pins.
     *
     * @return a list of all water bodies
     */
    @GetMapping
    public List<WaterBody> getAllWaters() {
        return waterCatalogService.findAll();
    }

    /**
     * Finds water bodies near a specified location.
     * {@code GET /api/waters/nearby?lat=&lon=&radiusMiles=25}
     *
     * @param lat the latitude of the center point
     * @param lon the longitude of the center point
     * @param radiusMiles the search radius in miles (default: 25)
     * @return a list of water bodies within the specified radius
     */
    @GetMapping("/nearby")
    public List<WaterBody> findNearby(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "25") double radiusMiles) {
        return waterCatalogService.findNearby(lat, lon, radiusMiles);
    }
}