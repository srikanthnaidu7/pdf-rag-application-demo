package com.example.pdfrag.service;

import com.example.pdfrag.model.Chunk;
import com.example.pdfrag.model.QuestionResponse;
import com.example.pdfrag.model.SearchResult;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RagService {

    private final PdfService pdfService;
    private final TextChunker textChunker;
    private final OllamaClient ollamaClient;
    private final FirestoreVectorStore vectorStore;

    public RagService(PdfService pdfService, TextChunker textChunker, OllamaClient ollamaClient,
                      FirestoreVectorStore vectorStore) {
        this.pdfService = pdfService;
        this.textChunker = textChunker;
        this.ollamaClient = ollamaClient;
        this.vectorStore = vectorStore;
    }

    public int indexPdf(MultipartFile pdf) {
        String text = pdfService.extractText(pdf);
        if (text.isBlank()) {
            throw new IllegalArgumentException("No text was found. This demo does not support scanned-image PDFs.");
        }

        List<Chunk> chunks = textChunker.split(text);
        for (Chunk chunk : chunks) {
            vectorStore.save(pdf.getOriginalFilename(), chunk, ollamaClient.createEmbedding(chunk.text()));
        }
        return chunks.size();
    }

    public QuestionResponse ask(String question) {
        List<SearchResult> sources = vectorStore.findClosest(ollamaClient.createEmbedding(question), 3);
        if (sources.isEmpty()) {
            return new QuestionResponse("No PDF chunks are indexed yet. Upload a PDF first.", sources);
        }

        String context = sources.stream()
                .map(source -> "[Source: " + source.sourceFile() + ", chunk " + source.chunkNumber() + "]\n" + source.text())
                .reduce("", (left, right) -> left + "\n\n" + right);

        String prompt = "You answer questions using only the PDF context below. "
                + "If the answer is not in the context, say: 'I could not find that in the company leave policy, please reach your supervisor or HR team for any policy.' "
                + "Keep the answer short and simple.\n\nPDF CONTEXT:\n"
                + context + "\n\nQUESTION:\n" + question;

        return new QuestionResponse(ollamaClient.answer(prompt), sources);
    }
}
