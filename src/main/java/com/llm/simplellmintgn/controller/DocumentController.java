
package com.llm.simplellmintgn.controller;

import com.llm.simplellmintgn.model.DocumentRequest;
import com.llm.simplellmintgn.model.SearchRequest;
import com.llm.simplellmintgn.model.SearchResult;
import com.llm.simplellmintgn.service.DocumentService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(
            DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    public Map<String, String> addDocument(
            @RequestBody DocumentRequest request) {

        documentService.addDocument(request);

        return Map.of(
                "id", request.id(),
                "status", "SUCCESS"
        );
    }

    @PostMapping("/search")
    public List<SearchResult> search(
            @RequestBody SearchRequest request) {

        return documentService.search(request);
    }

    @GetMapping("/count")
    public Map<String, Integer> count() {

        return Map.of(
                "count", documentService.count()
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        documentService.delete(id);
    }
}
