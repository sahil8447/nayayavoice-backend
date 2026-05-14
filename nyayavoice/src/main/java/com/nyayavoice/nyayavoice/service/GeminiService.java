package com.nyayavoice.nyayavoice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
public class GeminiService {

    @Value("${google.ai.key}")
    private String apiKey;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public String askAI(String prompt) throws Exception {
        if (prompt == null || prompt.isBlank()) {
            throw new RuntimeException("Prompt cannot be empty");
        }

        String url =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
                        + apiKey;

        String requestJson = mapper.writeValueAsString(
                java.util.Map.of(
                        "contents", java.util.List.of(
                                java.util.Map.of(
                                        "parts", java.util.List.of(
                                                java.util.Map.of("text", prompt)
                                        )
                                )
                        )
                )
        );

        RequestBody body = RequestBody.create(
                requestJson,
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null) {
                throw new RuntimeException("Empty response from Gemini");
            }

            String raw = response.body().string();

            if (!response.isSuccessful()) {
                throw new RuntimeException("Gemini API error: " + raw);
            }

            JsonNode root = mapper.readTree(raw);
            JsonNode textNode = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text");

            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                throw new RuntimeException("Gemini returned no text: " + raw);
            }

            return textNode.asText().trim();

        } catch (IOException e) {
            throw new RuntimeException("Failed to call Gemini API: " + e.getMessage(), e);
        }
    }
}