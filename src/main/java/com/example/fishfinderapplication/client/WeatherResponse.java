package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherResponse(
        Properties properties
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Properties(
            List<Period> periods
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Period(
            String name,
            String startTime,
            String endTime,
            boolean isDaytime,
            int temperature,
            String temperatureUnit,
            String windSpeed,
            String windDirection,
            String shortForecast,
            String detailedForecast,
            Measurement probabilityOfPrecipitation
    ) {
    }

    /** NWS wraps some values as {"unitCode": "...", "value": ...}; value may be null. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Measurement(
            String unitCode,
            Double value
    ) {
    }

}
