package com.moc.ratelimit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
class ItemController {

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** An endpoint with rate limiting (the path starts with /api/). */
    @GetMapping("/api/items")
    List<Map<String, Object>> listItems() {
        return List.of(
                Map.of("name", "Milk coffee", "price", 35000),
                Map.of("name", "Bac xiu", "price", 39000),
                Map.of("name", "Peach tea", "price", 45000));
    }
}
