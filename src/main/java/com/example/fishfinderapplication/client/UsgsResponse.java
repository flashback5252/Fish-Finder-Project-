package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record UsgsResponse(
        int numberReturned,
        List<Feature> features
) {

    public record Feature(
            String id,
            Properties properties,
            Geometry geometry
    ) {
    }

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
