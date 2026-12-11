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

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /** GET /api/weather?lat=&lon= (both required; NWS only covers US locations). */
    @GetMapping
    public WeatherResponse getForecast(
            @RequestParam double lat,
            @RequestParam double lon
    ) {
        return weatherService.getForecast(lat, lon);
    }

}
