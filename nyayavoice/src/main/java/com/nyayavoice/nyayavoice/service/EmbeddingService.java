package com.nyayavoice.nyayavoice.service;

import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {

    public double[] getEmbedding(String text) {
        try {
            if (text == null || text.isBlank()) {
                return null;
            }

            // Temporary safe fallback:
            // disable live embeddings until a working model/endpoint is configured
            return null;

        } catch (Exception e) {
            System.out.println("Embedding failed: " + e.getMessage());
            return null;
        }
    }
}