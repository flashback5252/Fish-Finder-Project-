package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * GeoJSON FeatureCollection returned by the USGS continuous-values endpoint.
 * Each feature is a single timestamped reading at a monitoring location.
 */
public record UsgsResponse(
        int numberReturned,
        List<Feature> features
) {

    /** One reading, with its values in properties and its location in geometry. */
    public record Feature(
            String id,
            Properties properties,
            Geometry geometry
    ) {
    }

    /** Reading details; time is ISO-8601 and value may be null if the sensor reported nothing. */
    public record Properties(
            @JsonProperty("monitoring_location_id") String monitoringLocationId,
            @JsonProperty("parameter_code") String parameterCode,
            String time,
            Double value,
            @JsonProperty("unit_of_measure") String unitOfMeasure,
            @JsonProperty("approval_status") String approvalStatus
    ) {
    }

    /** GeoJSON point; coordinates are [longitude, latitude]. */
    public record Geometry(
            String type,
            List<Double> coordinates
    ) {
    }

}
