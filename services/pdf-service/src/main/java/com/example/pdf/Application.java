package com.example.pdf;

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
        app.setDefaultProperties(Map.of("server.address", "127.0.0.1", "server.port", "8082"));
        app.run(args);
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }

    @PostMapping(value = "/internal/pdf", consumes = "application/pdf",
            produces = "text/plain;charset=UTF-8")
    public String process(@RequestHeader("X-Service-Key") String key,
                          @RequestBody byte[] body) {
        String expected = System.getenv("INTERNAL_SERVICE_KEY");
        if (expected == null || expected.isBlank() || !expected.equals(key)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (body.length > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
        }
        try {
            return service.docVanBan(body);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }

    @org.springframework.beans.factory.annotation.Autowired
    private DocPdfService service;
}
