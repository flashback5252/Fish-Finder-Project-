package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.WeatherClient;
import com.example.fishfinderapplication.client.WeatherResponse;
import org.springframework.stereotype.Service;

@Service
public class WeatherService {

    private final WeatherClient weatherClient;

    public WeatherService(WeatherClient weatherClient) {
        this.weatherClient = weatherClient;
    }

    public WeatherResponse getForecast(double lat, double lon) {
        return weatherClient.getForecast(lat, lon);
    }
}
