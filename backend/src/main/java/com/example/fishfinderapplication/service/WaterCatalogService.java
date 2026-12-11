package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.model.WaterBody;
import com.example.fishfinderapplication.util.GeoUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing water body catalog operations.
 * Loads water body data from a JSON resource and provides search functionality.
 */
@Service
public class WaterCatalogService {
        private final List<WaterBody> waters;

        /**
         * Constructs a new WaterCatalogService and loads water body data from waters.json.
         *
         * @param mapper the ObjectMapper for parsing JSON data
         * @throws IOException if waters.json cannot be read or parsed
         */
        public WaterCatalogService(ObjectMapper mapper) throws IOException {
            try (var in = new ClassPathResource("waters.json").getInputStream()) {
                this.waters = List.of(mapper.readValue(in, WaterBody[].class));
            }
        }

    /**
     * Retrieves all water bodies in the catalog.
     *
     * @return an unmodifiable list of all water bodies
     */
    public List<WaterBody> findAll() {
        return waters;
    }

        /**
         * Finds a water body by its unique identifier.
         *
         * @param id the unique identifier of the water body
         * @return an Optional containing the water body if found, or empty if not found
         */
        public Optional<WaterBody> findById(String id) {
            return waters.stream().filter(w -> w.id().equals(id)).findFirst();
        }

        /**
         * Finds water bodies within a specified radius of a given location.
         * Results are sorted by distance from the center point, nearest first.
         *
         * @param lat the latitude of the center point
         * @param lon the longitude of the center point
         * @param radiusMiles the search radius in miles
         * @return a list of water bodies within the specified radius, sorted by distance
         */
        public List<WaterBody> findNearby(double lat, double lon, double radiusMiles) {
            return waters.stream()
                    .filter(w -> GeoUtils.distanceMiles(lat, lon, w.lat(), w.lon()) <= radiusMiles)
                    .sorted(Comparator.comparingDouble(w -> GeoUtils.distanceMiles(lat, lon, w.lat(), w.lon())))
                    .toList();
        }
}
