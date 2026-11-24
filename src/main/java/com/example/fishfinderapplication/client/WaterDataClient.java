package com.example.fishfinderapplication.client;

import com.example.fishfinderapplication.model.WaterDataResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Calls the USGS Water Data OGC API (no API key needed for light use).
 * Docs: https://api.waterdata.usgs.gov/ogcapi/v1/
 */
@Component
public class WaterDataClient {

    private final RestClient restClient;

    public WaterDataClient(){
        this.restClient = RestClient.builder()
                .baseUrl("https://api.waterdata.usgs.gov")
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
