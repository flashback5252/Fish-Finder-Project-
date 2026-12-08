package com.example.fishfinderapplication.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.Builder;

/**
 * Defines one RestClient per external API, each with its own base URL and headers.
 * Clients pick theirs by bean name with @Qualifier.
 */
@Configuration
public class RestClientConfig {

    /** USGS Water Data API. */
    @Bean
    public RestClient usgsRestClient(Builder builder, @Value("${usgs.base-url}") String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .build();
    }

    /** National Weather Service API; rejects requests without a User-Agent. */
    @Bean
    public RestClient weatherRestClient(Builder builder,
                                        @Value("${natweather.base-url}") String baseUrl,
                                        @Value("${natweather.user-agent}") String userAgent) {
        return builder
                .baseUrl(baseUrl)
                .defaultHeader("User-Agent", userAgent)
                .defaultHeader("Accept", "application/geo+json")
                .build();
    }

    /** PA Fish and Boat Commission trout stocking site. */
    @Bean
    public RestClient stockingRestClient(Builder builder,
                                         @Value("${stocking.base-url}") String baseUrl,
                                         @Value("${stocking.user-agent}") String userAgent) {
        return builder
                .baseUrl(baseUrl)
                .defaultHeader("User-Agent", userAgent)
                .build();
    }
}
