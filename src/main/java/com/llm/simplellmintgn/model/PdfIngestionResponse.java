package com.llm.simplellmintgn.model;

public record PdfIngestionResponse(String documentId,
                                   String fileName,
                                   int pagesExtracted,
                                   int chunksGenerated,
                                   int embeddingsStored,
                                   long durationMs) {
}
