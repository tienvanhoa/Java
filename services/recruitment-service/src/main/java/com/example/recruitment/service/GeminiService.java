package com.example.recruitment.service;

import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;

@Service
public class GeminiService {
    private final InternalClient client;
    private final String model;

    public GeminiService(InternalClient client, @Value("${app.gemini.model}") String model) {
        this.client = client;
        this.model = model;
    }

    public String getTenMoHinh() {
        return model;
    }

    public String danhGia(String input) {
        return client.post("ai", "application/json; charset=UTF-8", input.getBytes(StandardCharsets.UTF_8), 75);
    }
}
