package com.llm.simplellmintgn.service;

import com.llm.simplellmintgn.model.DocumentRequest;
import com.llm.simplellmintgn.model.SearchRequest;
import com.llm.simplellmintgn.model.SearchResult;
import com.llm.simplellmintgn.model.VectorDocument;
import com.llm.simplellmintgn.store.InMemoryVectorStore;
import com.llm.simplellmintgn.utils.VectorUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DocumentService {
    private final InMemoryVectorStore  vectorStore;
    private final EmbeddingService embeddingService;

    public DocumentService(InMemoryVectorStore vectorStore, EmbeddingService embeddingService) {
        this.vectorStore = vectorStore;
        this.embeddingService = embeddingService;
    }

    public VectorDocument addDocument(DocumentRequest documentRequest) {
       float[] embeddings =  embeddingService.generateEmbedding(documentRequest.content());
       VectorDocument vectorDocument = new VectorDocument(documentRequest.id(),documentRequest.content(), documentRequest.metadata() == null
               ? Map.of()
               : Map.copyOf(documentRequest.metadata()),
               embeddings);
       if(vectorStore.addDocument(vectorDocument)){
           return vectorDocument;
       }else {
           return null;
       }
    }
    public List<SearchResult> search(SearchRequest request) {

        float[] queryEmbedding = embeddingService
                .generateEmbedding(request.query());

        return vectorStore.search(
                queryEmbedding,
                request.topK(),
                request.similarityThreshold()
        );
    }

    public int count() {
        return vectorStore.count();
    }

    public void delete(String id) {
        vectorStore.deleteDocument(id);
    }
}
