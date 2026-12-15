package com.example.fishfinderapplication.client;

import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Calls the PA Fish and Boat Commission trout stocking site (https://fbweb.pa.gov/TroutStocking).
 * The site has no JSON API; its search endpoint returns an HTML fragment where each stocking
 * is a div with a pipe-delimited "data-mapatt" attribute, which is what we parse.
 */
@Component
public class StockingClient {

    private final RestClient restClient;

    /**
     * Creates the client.
     *
     * @param restClient the RestClient configured for the trout stocking site
     */
    public StockingClient(@Qualifier("stockingRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Dates are yyyy-MM-dd; pass "" for either to leave that end of the range open.
     *
     * @param county    the county name, e.g. "Montgomery"
     * @param startDate the start of the range (yyyy-MM-dd), or "" to leave it open
     * @param endDate   the end of the range (yyyy-MM-dd), or "" to leave it open
     * @return the matching stockings, or an empty list if there are none
     */
    public List<StockingResponse> getStockings(String county, String startDate, String endDate) {
        String html = restClient.post()
                .uri("/Home/Secondpage")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new StockingRequest(county, startDate, endDate, "", "", ""))
                .retrieve()
                .body(String.class);

        return Jsoup.parse(html == null ? "" : html)
                .select(".stocksDiv[data-mapatt]").stream()
                .map(div -> StockingResponse.fromFields(div.attr("data-mapatt").split("\\|", -1)))
                .toList();
    }

    /** Field names must match what the site's JavaScript sends. */
    record StockingRequest(
            String County,
            String StartDate,
            String EndDate,
            String PageNumber,
            String Water,
            String Season
    ) {
    }

}
