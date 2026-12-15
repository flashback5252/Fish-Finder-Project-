package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.UsgsClient;
import com.example.fishfinderapplication.client.UsgsResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Fetches USGS water readings, caching results per site, parameter and limit.
 */
@Service
public class WaterDataService {

    private final UsgsClient usgsClient;

    /**
     * Creates the service.
     *
     * @param usgsClient the client used to call the USGS API
     */
    public WaterDataService(UsgsClient usgsClient) {
        this.usgsClient = usgsClient;
    }

    /**
     * Returns the most recent readings for one parameter at a site, using the cached result when available.
     *
     * @param monitoringLocationId the USGS site ID, e.g. "USGS-01473900"
     * @param parameterCode        the USGS parameter code, e.g. "00010" for water temperature
     * @param limit                the maximum number of readings to return
     * @return the USGS readings
     */
    @Cacheable("waterData")
    public UsgsResponse getContinuousValues(String monitoringLocationId, String parameterCode, int limit) {
        return usgsClient.getContinuousValues(monitoringLocationId, parameterCode, limit);
    }
}
