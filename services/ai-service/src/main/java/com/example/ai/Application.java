package com.example.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;

@SpringBootApplication
@RestController
public class Application {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(Application.class);
        app.setDefaultProperties(Map.of("server.address", "127.0.0.1", "server.port", "8083"));
        app.run(args);
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }

    @PostMapping(value = "/internal/ai", consumes = "application/json",
            produces = "text/plain;charset=UTF-8")
    public String process(@RequestHeader("X-Service-Key") String key,
                          @RequestBody String body) {
        String expected = System.getenv("INTERNAL_SERVICE_KEY");
        if (expected == null || expected.isBlank() || !expected.equals(key)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return service.danhGia(body);
    }

    @org.springframework.beans.factory.annotation.Autowired
    private GeminiService service;
}
