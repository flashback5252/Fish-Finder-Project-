package com.example.fishfinderapplication.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Calls the USGS Water Data OGC API (no API key needed for light use).
 * Docs: https://api.waterdata.usgs.gov/ogcapi/v1/
 */
@Component
public class UsgsClient {

    private final RestClient restClient;

    /**
     * Creates the client.
     *
     * @param restClient the RestClient configured for the USGS Water Data API
     */
    public UsgsClient(@Qualifier("usgsRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Returns the most recent readings for one parameter (e.g. "00010" = water temperature) at a site.
     *
     * @param monitoringLocationId the USGS site ID, e.g. "USGS-01473900"
     * @param parameterCode        the USGS parameter code
     * @param limit                the maximum number of readings to return
     * @return the USGS readings
     */
    public UsgsResponse getContinuousValues(String monitoringLocationId, String parameterCode, int limit) {
        return restClient.get()
                .uri(uri -> uri.path("/ogcapi/v1/collections/continuous/items")
                        .queryParam("monitoring_location_id", monitoringLocationId)
                        .queryParam("parameter_code", parameterCode)
                        .queryParam("limit", limit)
                        .queryParam("f", "json")
                        .build())
                .retrieve()
                .body(UsgsResponse.class);
    }
}
