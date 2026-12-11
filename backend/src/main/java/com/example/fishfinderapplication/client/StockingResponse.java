package com.example.fishfinderapplication.client;

/**
 * One trout stocking event. Species flags are true when that species was stocked.
 * The site fills either stockingDate (yyyy-MM-dd) or weekOf (MM-dd-yyyy), not both.
 */
public record StockingResponse(
        String water,
        String county,
        String section,
        String upperLimit,
        String lowerLimit,
        String stockingDate,
        String weekOf,
        boolean brookTrout,
        boolean brownTrout,
        boolean rainbowTrout,
        boolean goldenRainbowTrout,
        String meetingPlace,
        String meetingTime,
        String hatchery,
        String regulation,
        String regulationLink,
        String season
) {

    /** Field order matches the site's data-mapatt attribute (see PrintAllStockings in StockedWaters.js). */
    static StockingResponse fromFields(String[] f) {
        return new StockingResponse(
                field(f, 0), field(f, 1), field(f, 2), field(f, 3), field(f, 4),
                field(f, 5), field(f, 6),
                "X".equals(field(f, 7)), "X".equals(field(f, 8)),
                "X".equals(field(f, 9)), "X".equals(field(f, 10)),
                field(f, 11), field(f, 12), field(f, 13), field(f, 14), field(f, 15), field(f, 16)
        );
    }

    /** Returns the trimmed field at index i, or "" if the row is shorter than expected. */
    private static String field(String[] f, int i) {
        return i < f.length ? f[i].trim() : "";
    }

}
