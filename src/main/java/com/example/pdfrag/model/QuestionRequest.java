package com.example.pdfrag.model;

import jakarta.validation.constraints.NotBlank;

public record QuestionRequest(@NotBlank String question) {
}
