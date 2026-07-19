package com.example.pdfrag.model;

import java.util.List;

public record QuestionResponse(String answer, List<SearchResult> sources) {
}
