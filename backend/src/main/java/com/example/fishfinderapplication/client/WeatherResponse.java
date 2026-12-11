package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * NWS gridpoint forecast. Only the fields the app uses are mapped; the rest are ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherResponse(
        Properties properties
) {

    /** Forecast periods in chronological order. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Properties(
            List<Period> periods
    ) {
    }

    /** One forecast period (e.g. "Tonight", "Wednesday"); times are ISO-8601 with offset. */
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
