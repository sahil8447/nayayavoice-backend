package com.nyayavoice.nyayavoice.service;

import org.springframework.stereotype.Service;

@Service
public class JudgingService {

    public double scoreArgument(String opponentArgument, String aiResponse) {
        if (aiResponse == null || aiResponse.isBlank()) {
            return 0.0;
        }

        double score = 5.0;

        String lower = aiResponse.toLowerCase();

        if (lower.contains("my lord")) score += 1.0;
        if (lower.contains("article")) score += 1.0;
        if (lower.contains("constitutional")) score += 1.0;
        if (lower.contains("however") || lower.contains("therefore")) score += 1.0;
        if (aiResponse.length() > 120) score += 1.0;

        return Math.min(score, 10.0);
    }
}