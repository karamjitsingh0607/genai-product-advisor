package com.advisor.inventory;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProductController {

    private final ProductRepository products;
    private final RecommendationService recommendations;

    public ProductController(ProductRepository products, RecommendationService recommendations) {
        this.products = products;
        this.recommendations = recommendations;
    }

    @GetMapping("/products")
    public List<Product> all() {
        return products.findAll();
    }

    @GetMapping("/recommendations")
    public Map<String, String> recommend(@RequestParam String query) {
        return Map.of("answer", recommendations.recommend(query));
    }
}
