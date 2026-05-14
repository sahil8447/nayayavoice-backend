package com.nyayavoice.nyayavoice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nyayavoice.nyayavoice.model.DebateRecord;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class DebateMemoryService {

    private static final String FILE_PATH = "debates.json";
    private final ObjectMapper mapper = new ObjectMapper();

    public void saveRecord(DebateRecord record) {
        try {
            List<DebateRecord> records = loadAll();
            records.add(record);
            mapper.writeValue(new File(FILE_PATH), records);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<DebateRecord> loadAll() {
        try {
            File file = new File(FILE_PATH);
            if (!file.exists()) {
                return new ArrayList<>();
            }
            return mapper.readValue(file, new TypeReference<List<DebateRecord>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public List<DebateRecord> loadByUser(String userId) {
        List<DebateRecord> all = loadAll();
        List<DebateRecord> result = new ArrayList<>();

        for (DebateRecord record : all) {
            if (userId != null && userId.equals(record.getUserId())) {
                result.add(record);
            }
        }

        return result;
    }

    public List<DebateRecord> findTopScoredSimilarByUser(String userId, double[] inputEmbedding, int limit) {
        List<DebateRecord> userRecords = loadByUser(userId);

        if (inputEmbedding == null) {
            return new ArrayList<>();
        }

        return userRecords.stream()
                .filter(r -> r.getEmbedding() != null)
                .filter(r -> r.getEmbedding().length == inputEmbedding.length)
                .filter(r -> r.getScore() >= 7.0)
                .sorted((a, b) -> Double.compare(
                        cosineSimilarity(b.getEmbedding(), inputEmbedding),
                        cosineSimilarity(a.getEmbedding(), inputEmbedding)
                ))
                .limit(limit)
                .toList();
    }

    private double cosineSimilarity(double[] a, double[] b) {
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) {
            return 0.0;
        }

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}