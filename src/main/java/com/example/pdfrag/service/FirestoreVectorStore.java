package com.example.pdfrag.service;

import com.example.pdfrag.model.Chunk;
import com.example.pdfrag.model.SearchResult;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.VectorQuery;
import com.google.cloud.firestore.VectorQueryOptions;
import com.google.cloud.firestore.VectorQuerySnapshot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import org.springframework.stereotype.Repository;

@Repository
public class FirestoreVectorStore {

    private static final String COLLECTION = "ollamaRagChunks";
    private final Firestore firestore;

    public FirestoreVectorStore(Firestore firestore) {
        this.firestore = firestore;
    }

    public void save(String sourceFile, Chunk chunk, List<Double> embedding) {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("sourceFile", sourceFile);
        document.put("chunkNumber", chunk.number());
        document.put("text", chunk.text());
        document.put("embedding", FieldValue.vector(toDoubleArray(embedding)));
        waitFor(firestore.collection(COLLECTION).document(UUID.randomUUID().toString()).set(document));
    }

    public List<SearchResult> findClosest(List<Double> embedding, int topK) {
        CollectionReference collection = firestore.collection(COLLECTION);
        VectorQuery vectorQuery = collection.findNearest(
                "embedding",
                toDoubleArray(embedding),
                topK,
                VectorQuery.DistanceMeasure.COSINE,
                VectorQueryOptions.newBuilder().setDistanceResultField("distance").build());

        VectorQuerySnapshot snapshot = waitFor(vectorQuery.get());
        List<SearchResult> results = new ArrayList<>();
        for (DocumentSnapshot document : snapshot.getDocuments()) {
            results.add(new SearchResult(
                    document.getId(),
                    document.getString("sourceFile"),
                    document.getLong("chunkNumber").intValue(),
                    document.getString("text"),
                    document.getDouble("distance")));
        }
        return results;
    }

    private double[] toDoubleArray(List<Double> embedding) {
        return embedding.stream().mapToDouble(Double::doubleValue).toArray();
    }

    private <T> T waitFor(ApiFuture<T> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The Firestore request was interrupted.", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("The Firestore request failed.", exception.getCause());
        }
    }
}
