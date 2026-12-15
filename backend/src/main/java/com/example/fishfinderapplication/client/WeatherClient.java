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

    /**
     * Creates the client.
     *
     * @param restClient the RestClient configured for the National Weather Service API
     */
    public WeatherClient(@Qualifier("weatherRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Looks up the NWS forecast office and grid cell for a coordinate (NWS accepts at most 4 decimals).
     *
     * @param lat the latitude in decimal degrees
     * @param lon the longitude in decimal degrees
     * @return the forecast office and grid cell covering the coordinate
     */
    public PointResponse getPoint(double lat, double lon) {
        return restClient.get()
                .uri("/points/{lat},{lon}",
                        String.format(Locale.US, "%.4f", lat),
                        String.format(Locale.US, "%.4f", lon))
                .retrieve()
                .body(PointResponse.class);
    }

    /**
     * Returns the 12-hour-period forecast; NWS needs two calls since forecasts are keyed by grid, not lat/lon.
     *
     * @param lat the latitude in decimal degrees
     * @param lon the longitude in decimal degrees
     * @return the forecast for the coordinate
     */
    public WeatherResponse getForecast(double lat, double lon) {
        PointResponse.Properties p = getPoint(lat, lon).properties();
        return restClient.get()
                .uri("/gridpoints/{office}/{x},{y}/forecast",
                        p.gridId(), p.gridX(), p.gridY())
                .retrieve()
                .body(WeatherResponse.class);
    }

    /**
     * The subset of the /points response needed to build the forecast URL.
     *
     * @param properties the forecast office and grid cell
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PointResponse(Properties properties) {
        /**
         * The forecast office and grid cell covering a coordinate.
         *
         * @param gridId the NWS forecast office identifier
         * @param gridX  the grid cell x coordinate
         * @param gridY  the grid cell y coordinate
         */
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Properties(String gridId, int gridX, int gridY) {}
    }

}
