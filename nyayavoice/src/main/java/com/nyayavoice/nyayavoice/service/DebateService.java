package com.nyayavoice.nyayavoice.service;

import com.nyayavoice.nyayavoice.model.DebateRecord;
import com.nyayavoice.nyayavoice.model.DebateResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DebateService {

    private final GeminiService geminiService;
    private final DebateMemoryService memoryService;
    private final EmbeddingService embeddingService;
    private final JudgingService judgingService;
    private final FallbackLawyerService fallbackLawyerService;
    private final ConstitutionRagService constitutionRagService;

    public DebateService(GeminiService geminiService,
                         DebateMemoryService memoryService,
                         EmbeddingService embeddingService,
                         JudgingService judgingService,
                         FallbackLawyerService fallbackLawyerService,
                         ConstitutionRagService constitutionRagService) {
        this.geminiService = geminiService;
        this.memoryService = memoryService;
        this.embeddingService = embeddingService;
        this.judgingService = judgingService;
        this.fallbackLawyerService = fallbackLawyerService;
        this.constitutionRagService = constitutionRagService;
    }

    public DebateResponse generateArgument(String userId, String side, String opponentArgument) throws Exception {
        if (side == null || side.isBlank()) {
            throw new RuntimeException("Side cannot be empty");
        }

        if (opponentArgument == null || opponentArgument.isBlank()) {
            throw new RuntimeException("Opponent argument cannot be empty");
        }

        double[] inputEmbedding = embeddingService.getEmbedding(opponentArgument);

        List<DebateRecord> similarRecords =
                memoryService.findTopScoredSimilarByUser(userId, inputEmbedding, 3);

        StringBuilder memoryContext = new StringBuilder();

        if (!similarRecords.isEmpty()) {
            memoryContext.append("Strong past similar arguments from this user:\n");
            for (DebateRecord record : similarRecords) {
                memoryContext.append("- ").append(record.getAiResponse()).append("\n");
            }
        } else {
            memoryContext.append("No strong past arguments available.\n");
        }

        String constitutionContext =
                constitutionRagService.retrieveRelevantContext(opponentArgument);

        String prompt = """
                You are NyayaVoice, an AI Indian Constitutional Courtroom Advocate.

                ROLE:
                You are debating against a human law student in a courtroom simulation.

                YOUR SIDE:
                %s

                STYLE RULES:
                - Do NOT sound like a chatbot.
                - Do NOT give long textbook explanations.
                - Speak like a courtroom lawyer.
                - Be precise, sharp, and legally grounded.
                - Maximum response length: 90 words.
                - Use Indian constitutional terms naturally.
                - Use the Constitution PDF context below.
                - Refer to earlier memory only if directly relevant.
                - Give a counterargument, not a general answer.
                - Do not say "as an AI".
                - Do not use bullet points.

                LEGAL LANGUAGE TO USE WHEN RELEVANT:
                Article 14, Article 19, Article 21, due process, procedure established by law,
                reasonable restriction, proportionality, arbitrariness, constitutional morality,
                natural justice, fundamental rights, state action, judicial review,
                basic structure doctrine, manifest arbitrariness.

                CONSTITUTION PDF CONTEXT:
                %s

                RELEVANT MEMORY:
                %s

                HUMAN ARGUMENT:
                %s

                RESPONSE FORMAT:
                Start directly with a courtroom rebuttal such as:
                "With respect, counsel's submission is incomplete because..."

                NOW RESPOND AS A PROFESSIONAL INDIAN CONSTITUTIONAL LAWYER.
                """.formatted(
                side,
                constitutionContext,
                memoryContext.toString(),
                opponentArgument
        );

        String aiResponse;
        String source;

        try {
            aiResponse = geminiService.askAI(prompt);
            source = "AI_WITH_CONSTITUTION_RAG";
        } catch (Exception e) {
            System.out.println("Gemini failed, using fallback: " + e.getMessage());
            aiResponse = fallbackLawyerService.generateFallback(side, opponentArgument);
            source = "FALLBACK";
        }

        double score = judgingService.scoreArgument(opponentArgument, aiResponse);

        DebateRecord record = new DebateRecord(
                side,
                opponentArgument,
                aiResponse,
                System.currentTimeMillis()
        );

        record.setUserId(userId);
        record.setEmbedding(inputEmbedding);
        record.setScore(score);

        memoryService.saveRecord(record);

        return new DebateResponse(aiResponse, source);
    }
}