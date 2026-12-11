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

    public WeatherService(WeatherClient weatherClient) {
        this.weatherClient = weatherClient;
    }

    @Cacheable("forecasts")
    public WeatherResponse getForecast(double lat, double lon) {
        return weatherClient.getForecast(lat, lon);
    }
}
