package com.example.fishfinderapplication.controller;

import com.example.fishfinderapplication.client.WeatherResponse;
import com.example.fishfinderapplication.service.WeatherService;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoint for NWS weather forecasts.
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    /**
     * Creates the controller.
     *
     * @param weatherService the service that fetches forecasts
     */
    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * {@code GET /api/weather?lat=&lon=} (both required; NWS only covers US locations).
     *
     * @param lat the latitude in decimal degrees
     * @param lon the longitude in decimal degrees
     * @return the NWS forecast for the coordinate
     */
    @GetMapping
    public WeatherResponse getForecast(
            @RequestParam double lat,
            @RequestParam double lon
    ) {
        return weatherService.getForecast(lat, lon);
    }

}
