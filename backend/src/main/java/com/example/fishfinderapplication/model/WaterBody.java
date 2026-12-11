package com.example.fishfinderapplication.model;

import java.util.List;

/**
 * Represents a water body in the fish finder application.
 * Contains information about lakes and streams including location, access, and fishing regulations.
 */
public record WaterBody(
        /**
         * Unique identifier for the water body.
         */
        String id,
        /**
         * Name of the water body.
         */
        String name,
        /**
         * Type of water body (lake or stream).
         */
        WaterType type,
        /**
         * County where the water body is located.
         */
        String county,
        /**
         * Description of parking access to the water body.
         */
        String parkingAccess,
        /**
         * Latitude coordinate of the water body.
         */
        double lat,
        /**
         * Longitude coordinate of the water body.
         */
        double lon,
        /**
         * USGS station ID for water data monitoring.
         */
        String usgsStationId,
        /**
         * Name used for stocking records.
         */
        String stockingName,
        /**
         * Summary of fishing regulations for this water body.
         */
        String regulationSummary,
        /**
         * URL to detailed fishing regulations.
         */
        String regulationsUrl,
        /**
         * List of fish species that are stocked in this water body.
         */
        List<String> stockedSpecies
) {
    /**
     * Enum representing the type of water body.
     */
    public enum WaterType { LAKE, STREAM }
}