package com.example.fishfinderapplication.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Timeouts shared by every outbound RestClient (USGS, NWS, PFBC, Gemini).
 * Bound from {@code app.http.*} in application.properties.
 *
 * @param connectTimeout how long to wait to open a connection
 * @param readTimeout    how long to wait for a response once connected
 */
@ConfigurationProperties(prefix = "app.http")
public record HttpClientProperties(
        @DefaultValue("5s") Duration connectTimeout,
        @DefaultValue("15s") Duration readTimeout
) {
}
