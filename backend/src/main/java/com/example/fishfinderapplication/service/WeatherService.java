package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.WeatherClient;
import com.example.fishfinderapplication.client.WeatherResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Fetches NWS forecasts, caching results per exact lat/lon pair.
 */
@Service
public class WeatherService {

    private final WeatherClient weatherClient;

    /**
     * Creates the service.
     *
     * @param weatherClient the client used to call the National Weather Service API
     */
    public WeatherService(WeatherClient weatherClient) {
        this.weatherClient = weatherClient;
    }

    /**
     * Returns the forecast for a coordinate, using the cached result when available.
     *
     * @param lat the latitude in decimal degrees
     * @param lon the longitude in decimal degrees
     * @return the NWS forecast
     */
    @Cacheable("forecasts")
    public WeatherResponse getForecast(double lat, double lon) {
        return weatherClient.getForecast(lat, lon);
    }
}
