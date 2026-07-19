package com.example.pdfrag.service;

import com.example.pdfrag.model.Chunk;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TextChunker {

    private static final int CHUNK_SIZE = 800;
    private static final int OVERLAP = 100;

    public List<Chunk> split(String text) {
        List<Chunk> chunks = new ArrayList<>();
        int start = 0;
        int number = 1;

        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            chunks.add(new Chunk(text.substring(start, end), number++));
            start += CHUNK_SIZE - OVERLAP;
        }

        return chunks;
    }
}
