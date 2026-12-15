package com.example.fishfinderapplication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Fish Finder backend.
 * Exposes REST endpoints under /api/** for water data, weather forecasts and trout stockings.
 */
@SpringBootApplication
public class FishFinderApplication {

     /**
      * Starts the Spring Boot application.
      *
      * @param args command-line arguments passed to Spring Boot
      */
     public static void main(String[] args) {
        SpringApplication.run(FishFinderApplication.class, args);
    }

}
