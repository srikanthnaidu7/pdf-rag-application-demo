package com.example.pdfrag.model;

public record SearchResult(String id, String sourceFile, int chunkNumber, String text, Double distance) {
}
