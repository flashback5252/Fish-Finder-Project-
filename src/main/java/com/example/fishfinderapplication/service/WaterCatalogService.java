package com.example.fishfinderapplication.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

public class WaterCatalogService {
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

        // findNearby(...) from before
    }
}
