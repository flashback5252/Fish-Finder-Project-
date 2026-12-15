package com.example.fishfinderapplication.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.Builder;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Defines one RestClient per external API, each with its own base URL, headers and timeouts.
 * Clients pick theirs by bean name with @Qualifier.
 * Timeouts come from {@link HttpClientProperties} so a slow upstream API can't hang a request forever;
 * a timeout surfaces as a ResourceAccessException, which GlobalExceptionHandler maps to 504.
 */
@Configuration
@EnableConfigurationProperties({HttpClientProperties.class, GeminiProperties.class})
public class RestClientConfig {

    private final HttpClientProperties http;

    /**
     * Creates the configuration.
     *
     * @param http the timeout settings shared by the HTTP clients
     */
    public RestClientConfig(HttpClientProperties http) {
        this.http = http;
    }

    /**
     * USGS Water Data API.
     *
     * @param builder Spring's preconfigured RestClient builder
     * @param baseUrl the API root URL
     * @return the client for the USGS API
     */
    @Bean
    public RestClient usgsRestClient(Builder builder, @Value("${usgs.base-url}") String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory(http.readTimeout()))
                .build();
    }

    /**
     * National Weather Service API; rejects requests without a User-Agent.
     *
     * @param builder   Spring's preconfigured RestClient builder
     * @param baseUrl   the API root URL
     * @param userAgent the User-Agent header sent with every request
     * @return the client for the National Weather Service API
     */
    @Bean
    public RestClient weatherRestClient(Builder builder,
                                        @Value("${natweather.base-url}") String baseUrl,
                                        @Value("${natweather.user-agent}") String userAgent) {
        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory(http.readTimeout()))
                .defaultHeader("User-Agent", userAgent)
                .defaultHeader("Accept", "application/geo+json")
                .build();
    }

    /**
     * PA Fish and Boat Commission trout stocking site.
     *
     * @param builder   Spring's preconfigured RestClient builder
     * @param baseUrl   the site root URL
     * @param userAgent the User-Agent header sent with every request
     * @return the client for the trout stocking site
     */
    @Bean
    public RestClient stockingRestClient(Builder builder,
                                         @Value("${stocking.base-url}") String baseUrl,
                                         @Value("${stocking.user-agent}") String userAgent) {
        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory(http.readTimeout()))
                .defaultHeader("User-Agent", userAgent)
                .build();
    }

    /**
     * Google Gemini API. The key is sent as a header (not a URL query parameter)
     * so it never shows up in logs or exception messages.
     *
     * @param builder Spring's preconfigured RestClient builder
     * @param gemini  the Gemini settings
     * @return the client for the Gemini API
     */
    @Bean
    public RestClient geminiRestClient(Builder builder, GeminiProperties gemini) {
        builder.baseUrl(gemini.baseUrl())
                .requestFactory(requestFactory(gemini.readTimeout()))
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE);
        if (gemini.isConfigured()) {
            builder.defaultHeader("x-goog-api-key", gemini.apiKey());
        }
        return builder.build();
    }

    /** JDK HttpClient-backed factory with the shared connect timeout and the given read timeout. */
    private ClientHttpRequestFactory requestFactory(Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(http.connectTimeout())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeout);
        return factory;
    }
}
