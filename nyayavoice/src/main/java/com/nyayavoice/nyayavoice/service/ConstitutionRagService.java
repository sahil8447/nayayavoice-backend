package com.nyayavoice.nyayavoice.service;

import jakarta.annotation.PostConstruct;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ConstitutionRagService {

    private final List<String> chunks = new ArrayList<>();

    @PostConstruct
    public void loadConstitutionPdf() {
        try {
            ClassPathResource resource = new ClassPathResource("constitution/constitution_of_india.pdf");

            try (InputStream inputStream = resource.getInputStream();
                 PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {

                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);

                String[] parts = text.split("(?i)(?=Article\\s+\\d+)");

                for (String part : parts) {
                    String cleaned = part.trim();
                    if (cleaned.length() > 100) {
                        chunks.add(cleaned);
                    }
                }
            }

            System.out.println("Constitution PDF loaded. Chunks: " + chunks.size());

        } catch (Exception e) {
            System.out.println("Failed to load Constitution PDF: " + e.getMessage());
        }
    }

    public String retrieveRelevantContext(String query) {
        if (chunks.isEmpty()) {
            return "No Constitution PDF context available.";
        }

        return chunks.stream()
                .sorted(Comparator.comparingInt((String chunk) -> score(chunk, query)).reversed())
                .limit(3)
                .map(this::limitChunk)
                .reduce("", (a, b) -> a + "\n\n" + b);
    }

    private int score(String chunk, String query) {
        int score = 0;

        String lowerChunk = chunk.toLowerCase();
        String lowerQuery = query.toLowerCase();

        String[] words = lowerQuery.split("\\W+");

        for (String word : words) {
            if (word.length() > 3 && lowerChunk.contains(word)) {
                score += 2;
            }
        }

        if (containsAny(lowerQuery, "life", "liberty", "detention", "privacy", "due process")) {
            if (lowerChunk.contains("article 21")) score += 40;
        }

        if (containsAny(lowerQuery, "equality", "arbitrary", "arbitrariness", "discrimination")) {
            if (lowerChunk.contains("article 14")) score += 40;
        }

        if (containsAny(lowerQuery, "speech", "expression", "protest", "restriction")) {
            if (lowerChunk.contains("article 19")) score += 40;
        }

        if (containsAny(lowerQuery, "religion", "faith", "worship")) {
            if (lowerChunk.contains("article 25")) score += 40;
        }

        if (containsAny(lowerQuery, "education")) {
            if (lowerChunk.contains("article 21a")) score += 40;
        }

        return score;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) return true;
        }
        return false;
    }

    private String limitChunk(String chunk) {
        return chunk.length() <= 1000 ? chunk : chunk.substring(0, 1000);
    }
}