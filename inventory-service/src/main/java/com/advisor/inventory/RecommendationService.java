package com.advisor.inventory;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/** First version: sends the whole in-stock catalogue to a local LLM through Ollama. */
@Service
public class RecommendationService {

    private final ProductRepository products;
    private final RestClient ollama;
    private final String model;

    public RecommendationService(ProductRepository products,
                                 @Value("${ollama.url}") String url,
                                 @Value("${ollama.model}") String model) {
        this.products = products;
        this.ollama = RestClient.create(url);
        this.model = model;
    }

    public String recommend(String query) {
        String catalogue = products.findAll().stream()
                .filter(p -> p.getStock() > 0)
                .map(p -> "- %s (Rs. %s): %s".formatted(p.getName(), p.getPrice(), p.getDescription()))
                .collect(Collectors.joining("\n"));

        String prompt = """
                You are a product advisor. Recommend only products from this catalogue.
                If nothing fits, say so.

                Catalogue:
                %s

                Customer request: %s
                """.formatted(catalogue, query);

        JsonNode response = ollama.post()
                .uri("/api/generate")
                .body(Map.of("model", model, "prompt", prompt, "stream", false))
                .retrieve()
                .body(JsonNode.class);
        return response.path("response").asText();
    }
}
