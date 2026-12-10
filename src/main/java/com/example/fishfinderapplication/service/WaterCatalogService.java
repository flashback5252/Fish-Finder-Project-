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

@Service
public class WaterCatalogService {
        private final List<WaterBody> waters;

        public WaterCatalogService(ObjectMapper mapper) throws IOException {
            try (var in = new ClassPathResource("waters.json").getInputStream()) {
                this.waters = List.of(mapper.readValue(in, WaterBody[].class));
            }
        }

        public Optional<WaterBody> findById(String id) {
            return waters.stream().filter(w -> w.id().equals(id)).findFirst();
        }

        public List<WaterBody> findNearby(double lat, double lon, double radiusMiles) {
            return waters.stream()
                    .filter(w -> GeoUtils.distanceMiles(lat, lon, w.lat(), w.lon()) <= radiusMiles)
                    .sorted(Comparator.comparingDouble(w -> GeoUtils.distanceMiles(lat, lon, w.lat(), w.lon())))
                    .toList();
        }
}
