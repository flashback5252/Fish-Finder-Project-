package com.example.fishfinderapplication.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient usgsRestClient(RestClient.Builder builder, @Value("${usgs.base-url}") String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .build();
    }

    @Bean
    public RestClient weatherRestClient(RestClient.Builder builder,
                                        @Value("${natweather.base-url}") String baseUrl,
                                        @Value("${natweather.user-agent}") String userAgent) {
        return builder
                .baseUrl(baseUrl)
                .defaultHeader("User-Agent", userAgent)
                .defaultHeader("Accept", "application/geo+json")
                .build();
    }

    @Bean
    public RestClient stockingRestClient(RestClient.Builder builder,
                                         @Value("${stocking.base-url}") String baseUrl,
                                         @Value("${stocking.user-agent}") String userAgent) {
        return builder
                .baseUrl(baseUrl)
                .defaultHeader("User-Agent", userAgent)
                .build();
    }
}
