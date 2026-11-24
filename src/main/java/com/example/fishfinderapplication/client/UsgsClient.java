package com.example.fishfinderapplication.client;

import com.example.fishfinderapplication.model.WaterDataResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Calls the USGS Water Data OGC API (no API key needed for light use).
 * Docs: https://api.waterdata.usgs.gov/ogcapi/v1/
 */
@Component
public class UsgsClient {

    private final RestClient restClient;

    public UsgsClient(@Value("${usgs.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public WaterDataResponse getContinuousValues(String monitoringLocationId, String parameterCode, int limit) {
        return restClient.get()
                .uri(uri -> uri.path("/ogcapi/v1/collections/continuous/items")
                        .queryParam("monitoring_location_id", monitoringLocationId)
                        .queryParam("parameter_code", parameterCode)
                        .queryParam("limit", limit)
                        .queryParam("f", "json")
                        .build())
                .retrieve()
                .body(WaterDataResponse.class);
    }
}
