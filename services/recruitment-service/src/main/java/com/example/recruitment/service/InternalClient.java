package com.example.recruitment.service;

import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.io.IOException;

@Service
public class InternalClient {
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    public String post(String service, String type, byte[] data, int seconds) {
        String key = System.getenv("INTERNAL_SERVICE_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Missing INTERNAL_SERVICE_KEY");
        }
        String base = System.getenv().getOrDefault(service.toUpperCase(java.util.Locale.ROOT) + "_SERVICE_URL",
                "http://127.0.0.1:" + (service.equals("pdf") ? 8082 : 8083));
        var request = HttpRequest.newBuilder(URI.create(base + "/internal/" + service))
                .timeout(Duration.ofSeconds(seconds))
                .header("X-Service-Key", key)
                .header("Content-Type", type)
                .POST(HttpRequest.BodyPublishers.ofByteArray(data)).build();
        try {
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 422) {
                throw new IllegalArgumentException("Khong doc duoc PDF hoac PDF khong cho phep trich xuat");
            }
            if (response.statusCode() != 200) {
                throw new IllegalStateException(service + " HTTP " + response.statusCode());
            }
            return response.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(service + " interrupted", e);
        } catch (IOException e) {
            throw new IllegalStateException(service + " unavailable", e);
        }
    }
}
