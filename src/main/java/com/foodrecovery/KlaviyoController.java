package com.foodrecovery;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@RestController
public class KlaviyoController {

    @GetMapping("/api/klaviyo/test")
    public ResponseEntity<String> testConnection() {

        String apiKey = System.getenv("KLAVIYO_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            return ResponseEntity.status(500)
                    .body("Klaviyo API key not configured.");
        }

        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://a.klaviyo.com/api/lists"))
                    .header("Authorization", "Klaviyo-API-Key " + apiKey)
                    .header("revision", "2026-10-15")
                    .header("accept", "application/vnd.api+json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            return ResponseEntity.status(response.statusCode())
                    .body(response.body());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseEntity.status(500)
                    .body("Request interrupted.");
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body("Connection to Klaviyo failed.");
        }
    }
}