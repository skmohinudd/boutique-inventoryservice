package com.boutique.inventory.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(
            RestClient.Builder restClientBuilder,
            @Value("${clients.product-service.base-url}")
            String productServiceBaseUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(productServiceBaseUrl)
                .build();
    }

    public ProductClientResponse getProduct(UUID productId) {
        return restClient
                .get()
                .uri("/api/v1/products/{productId}", productId)
                .retrieve()
                .onStatus(
                        HttpStatusCode::is4xxClientError,
                        (request, response) -> {
                            throw new IllegalArgumentException(
                                    "Product does not exist: " + productId
                            );
                        }
                )
                .body(ProductClientResponse.class);
    }
}