package com.example.recruitment.service;

import org.springframework.stereotype.Service;
import java.nio.file.*;
import java.io.IOException;

@Service
public class DocPdfService {
    private final InternalClient client = new InternalClient();

    public String docVanBan(Path path) {
        try {
            return client.post("pdf", "application/pdf", Files.readAllBytes(path), 30);
        } catch (IOException e) {
            throw new IllegalArgumentException("Khong doc duoc PDF", e);
        }
    }
}
