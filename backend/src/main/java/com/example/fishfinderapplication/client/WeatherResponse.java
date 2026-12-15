package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * NWS gridpoint forecast. Only the fields the app uses are mapped; the rest are ignored.
 *
 * @param properties the forecast contents
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherResponse(
        Properties properties
) {

    /**
     * Forecast periods in chronological order.
     *
     * @param periods the forecast periods, earliest first
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Properties(
            List<Period> periods
    ) {
    }

    /**
     * One forecast period (e.g. "Tonight", "Wednesday"); times are ISO-8601 with offset.
     *
     * @param name                       the display name of the period, e.g. "Tonight"
     * @param startTime                  the start of the period (ISO-8601 with offset)
     * @param endTime                    the end of the period (ISO-8601 with offset)
     * @param isDaytime                  true for a daytime period, false for a nighttime period
     * @param temperature                the forecast temperature, in temperatureUnit
     * @param temperatureUnit            the temperature unit, e.g. "F"
     * @param windSpeed                  the wind speed as text, e.g. "5 to 10 mph"
     * @param windDirection              the compass direction the wind blows from, e.g. "NW"
     * @param shortForecast              a brief summary, e.g. "Partly Sunny"
     * @param detailedForecast           the full text forecast
     * @param probabilityOfPrecipitation the chance of precipitation
     */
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

    /**
     * NWS wraps some values as {"unitCode": "...", "value": ...}; value may be null.
     *
     * @param unitCode the unit of the value, e.g. "wmoUnit:percent"
     * @param value    the measured value, or null if not available
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Measurement(
            String unitCode,
            Double value
    ) {
    }

}
