package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Locale;

/**
 * Calls the National Weather Service API (no API key, but a User-Agent is required).
 * Docs: https://www.weather.gov/documentation/services-web-api
 */
@Component
public class WeatherClient {

    private final RestClient restClient;

    public WeatherClient(@Qualifier("weatherRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /** Looks up the NWS forecast office and grid cell for a coordinate (NWS accepts at most 4 decimals). */
    public PointResponse getPoint(double lat, double lon) {
        return restClient.get()
                .uri("/points/{lat},{lon}",
                        String.format(Locale.US, "%.4f", lat),
                        String.format(Locale.US, "%.4f", lon))
                .retrieve()
                .body(PointResponse.class);
    }

    /** Returns the 12-hour-period forecast; NWS needs two calls since forecasts are keyed by grid, not lat/lon. */
    public WeatherResponse getForecast(double lat, double lon) {
        PointResponse.Properties p = getPoint(lat, lon).properties();
        return restClient.get()
                .uri("/gridpoints/{office}/{x},{y}/forecast",
                        p.gridId(), p.gridX(), p.gridY())
                .retrieve()
                .body(WeatherResponse.class);
    }

    /** The subset of the /points response needed to build the forecast URL. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PointResponse(Properties properties) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Properties(String gridId, int gridX, int gridY) {}
    }

}
