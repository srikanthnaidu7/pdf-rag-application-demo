package com.example.pdfrag.service;

import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfService {

    public String extractText(MultipartFile pdf) {
        try (PDDocument document = Loader.loadPDF(pdf.getBytes())) {
            return new PDFTextStripper().getText(document).replaceAll("\\s+", " ").trim();
        } catch (IOException exception) {
            throw new IllegalArgumentException("Could not read this PDF. Please upload a normal text-based PDF.", exception);
        }
    }
}
