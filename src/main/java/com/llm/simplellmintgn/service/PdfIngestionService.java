package com.llm.simplellmintgn.service;

import com.llm.simplellmintgn.model.PdfIngestionResponse;
import com.llm.simplellmintgn.model.VectorDocument;
import com.llm.simplellmintgn.store.InMemoryVectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class PdfIngestionService {
    private final EmbeddingService embeddingService;
    private final InMemoryVectorStore inMemoryVectorStore;
    private final int chunkSize;

    public PdfIngestionService(EmbeddingService embeddingService,
                               InMemoryVectorStore inMemoryVectorStore,
                               @Value("${app.ingestion.chunk-size}") int chunkSize) {
        this.embeddingService = embeddingService;
        this.inMemoryVectorStore = inMemoryVectorStore;
        this.chunkSize = chunkSize;
    }

    /**
     * Extracts PDF text and indexes each token-based chunk for similarity search.
     * Each upload receives a new document ID, even when the filename is reused.
     * Storage is incremental. If embedding fails, previously stored chunks remain searchable.
     *
     * @param multipartFile uploaded PDF
     * @return upload identity, page and chunk counts, successful writes and elapsed milliseconds
     * @throws IllegalArgumentException if the upload is empty
     */
    public PdfIngestionResponse ingest(MultipartFile multipartFile) {
        long startTime = System.nanoTime();
        if (multipartFile.isEmpty()) {
            throw new IllegalArgumentException("PDF is empty");
        }

        String docId = UUID.randomUUID().toString();
        String fileName = multipartFile.getOriginalFilename();

        // Split pages independently so each chunk retains its source page metadata.
        PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                .withPagesPerDocument(1)
                .build();
        List<Document> pages = new PagePdfDocumentReader(multipartFile.getResource(), config).get();
        // The configured chunk size is a target token count per chunk.
        TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(chunkSize).build();
        List<Document> chunks = splitter.apply(pages);

        int embeddingsStored = 0;
        for (int index = 0; index < chunks.size(); index++) {
            Document chunk = chunks.get(index);
            String text = chunk.getText();
            // Skip chunks with no searchable text to avoid unnecessary embedding calls.
            if (text == null || text.isBlank()) {
                continue;
            }

            // Convert Spring AI metadata, including numeric page numbers, to strings for VectorDocument.
            Map<String, String> metadata = new HashMap<>();
            chunk.getMetadata().forEach((key, value) -> metadata.put(key, String.valueOf(value)));
            // Link search results to the original upload, even when filenames repeat.
            metadata.put("documentId", docId);
            if (fileName != null) {
                metadata.put("fileName", fileName);
            }
            // Track order across the entire PDF because Spring AI's chunk_index restarts on each page.
            metadata.put("chunkIndex", Integer.toString(index));

            // The store keys entries by ID. Include the zero-based index to avoid overwriting sibling chunks.
            String chunkId = docId + ":" + index;
            // Embed only the text so filenames and page numbers do not influence similarity scores.
            float[] embedding = embeddingService.generateEmbedding(text);
            // Count only successful writes so callers can compare stored embeddings with generated chunks.
            if (inMemoryVectorStore.addDocument(new VectorDocument(chunkId, text, metadata, embedding))) {
                embeddingsStored++;
            }
        }

        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
        return new PdfIngestionResponse(docId, fileName, pages.size(), chunks.size(), embeddingsStored, durationMs);
    }
}
