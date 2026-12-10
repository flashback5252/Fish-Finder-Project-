package com.example.fishfinderapplication.model;

public record WaterBody(
        String id,              // your own ID, e.g. "spring-creek-centre"
        String name,            // "Spring Creek"
        WaterType type,         // LAKE or STREAM
        String county,          // "Centre"
        double lat,
        double lon,

        // IDs that link this water to each external API (null if that API has no data for it)
        String usgsStationId,   // "USGS-01546500"
        String stockingName,    // matches WtrName in the PFBC layer
        String regulationName   // matches Reg_Name, if you use it//
) {
    public enum WaterType { LAKE, STREAM }
}




