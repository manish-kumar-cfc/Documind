package com.ragchatbot.ragchatbot;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final TextChunker textChunker = new TextChunker();
    private final DocumentStore documentStore;

    public DocumentController(DocumentStore documentStore) {
        this.documentStore = documentStore;
    }

    @PostMapping("/upload")
    public String uploadDocument(
            @RequestParam("file") MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            return "Please select a PDF file.";
        }

        List<PageChunk> allChunks = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            int totalPages = document.getNumberOfPages();

            for (int pageNumber = 1; pageNumber <= totalPages; pageNumber++) {

                stripper.setStartPage(pageNumber);
                stripper.setEndPage(pageNumber);

                String pageText = stripper.getText(document);

                List<PageChunk> pageChunks =
                        textChunker.chunkText(pageText, pageNumber);

                allChunks.addAll(pageChunks);
            }
        }

        String documentId = documentStore.saveChunks(allChunks);

        return "PDF uploaded successfully!\n"
                + "Document ID: " + documentId
                + "\nTotal Chunks: " + allChunks.size();
    }

    @GetMapping("/{documentId}")
    public List<String> getDocumentChunks(
            @PathVariable String documentId) {

        return documentStore.getChunks(documentId);
    }
}