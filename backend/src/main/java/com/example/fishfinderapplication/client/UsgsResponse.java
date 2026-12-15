package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * GeoJSON FeatureCollection returned by the USGS continuous-values endpoint.
 * Each feature is a single timestamped reading at a monitoring location.
 *
 * @param numberReturned the number of readings in this response
 * @param features       the readings
 */
public record UsgsResponse(
        int numberReturned,
        List<Feature> features
) {

    /**
     * One reading, with its values in properties and its location in geometry.
     *
     * @param id         the unique ID of the reading
     * @param properties the reading details
     * @param geometry   the location of the monitoring site
     */
    public record Feature(
            String id,
            Properties properties,
            Geometry geometry
    ) {
    }

    /**
     * Reading details; time is ISO-8601 and value may be null if the sensor reported nothing.
     *
     * @param monitoringLocationId the USGS site ID, e.g. "USGS-01473900"
     * @param parameterCode        the USGS parameter code, e.g. "00010" for water temperature
     * @param time                 when the reading was taken (ISO-8601)
     * @param value                the measured value, or null if the sensor reported nothing
     * @param unitOfMeasure        the unit of the value
     * @param approvalStatus       the USGS review status of the reading, e.g. "Provisional"
     */
    public record Properties(
            @JsonProperty("monitoring_location_id") String monitoringLocationId,
            @JsonProperty("parameter_code") String parameterCode,
            String time,
            Double value,
            @JsonProperty("unit_of_measure") String unitOfMeasure,
            @JsonProperty("approval_status") String approvalStatus
    ) {
    }

    /**
     * GeoJSON point; coordinates are [longitude, latitude].
     *
     * @param type        the GeoJSON geometry type, e.g. "Point"
     * @param coordinates the longitude followed by the latitude
     */
    public record Geometry(
            String type,
            List<Double> coordinates
    ) {
    }

}
