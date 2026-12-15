package com.example.fishfinderapplication.model;

import java.util.List;

/**
 * Represents a water body in the fish finder application.
 * Contains information about lakes and streams including location, access, and fishing regulations.
 *
 * @param id                unique identifier for the water body
 * @param name              name of the water body
 * @param type              type of water body (lake or stream)
 * @param county            county where the water body is located
 * @param parkingAccess     description of parking access to the water body
 * @param lat               latitude coordinate of the water body
 * @param lon               longitude coordinate of the water body
 * @param usgsStationId     USGS station ID for water data monitoring
 * @param stockingName      name used for stocking records
 * @param regulationSummary summary of fishing regulations for this water body
 * @param regulationsUrl    URL to detailed fishing regulations
 * @param stockedSpecies    list of fish species that are stocked in this water body
 */
public record WaterBody(
        String id,
        String name,
        WaterType type,
        String county,
        String parkingAccess,
        double lat,
        double lon,
        String usgsStationId,
        String stockingName,
        String regulationSummary,
        String regulationsUrl,
        List<String> stockedSpecies
) {
    /**
     * Enum representing the type of water body.
     */
    public enum WaterType {
        /** A lake or other still water. */
        LAKE,
        /** A stream, creek or river. */
        STREAM
    }
}