package com.example.pdfrag.web;

import com.example.pdfrag.model.QuestionRequest;
import com.example.pdfrag.model.QuestionResponse;
import com.example.pdfrag.service.RagService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/documents")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        boolean looksLikePdf = file.getOriginalFilename() != null && file.getOriginalFilename().toLowerCase().endsWith(".pdf");
        if (file.isEmpty() || !looksLikePdf) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please upload a PDF file."));
        }

        int chunks = ragService.indexPdf(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "PDF indexed successfully.",
                "chunksStored", chunks));
    }

    @PostMapping("/questions")
    public QuestionResponse ask(@Valid @RequestBody QuestionRequest request) {
        return ragService.ask(request.question());
    }
}
