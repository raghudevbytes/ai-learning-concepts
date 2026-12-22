package com.llm.simplellmintgn.controller;

import com.llm.simplellmintgn.model.EmbeddingRequest;
import com.llm.simplellmintgn.model.SimilarityRequest;
import com.llm.simplellmintgn.model.SimilarityResponse;
import com.llm.simplellmintgn.service.EmbeddingService;
import com.llm.simplellmintgn.utils.VectorUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/embedding")
public class EmbeddingController {
    EmbeddingService embeddingService;
    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }
    @PostMapping("/compare")
    public SimilarityResponse compare(@RequestBody SimilarityRequest similarityRequest){
        float[] a = embeddingService.generateEmbedding(similarityRequest.text1());
        float[] b = embeddingService.generateEmbedding(similarityRequest.text2());
        double similarity = VectorUtils.cosineSimilarity(a, b);
        return new SimilarityResponse(
                similarityRequest.text1(),
                similarityRequest.text2(),
                similarity
        );
    }
}
