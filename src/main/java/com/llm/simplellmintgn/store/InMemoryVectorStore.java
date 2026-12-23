package com.llm.simplellmintgn.store;

import com.llm.simplellmintgn.model.SearchResult;
import com.llm.simplellmintgn.model.VectorDocument;
import com.llm.simplellmintgn.utils.VectorUtils;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryVectorStore {
    private final Map<String, VectorDocument> documents = new ConcurrentHashMap<>();

    public boolean addDocument(VectorDocument document) {
        try {
            documents.put(document.id(), document);
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
        return true;
    }
    public Integer count(){
        return documents.size();
    }
    public boolean deleteDocument(String id){
        documents.remove(id);
        return true;
    }
    public List<SearchResult> search(float[] queryEmbedding,int topK,double similarityThreshold) {

        return documents.values()
                .stream()
                .map(document -> {

                    double score = VectorUtils.cosineSimilarity(
                            queryEmbedding,
                            document.embedding()
                    );

                    return new SearchResult(
                            document.id(),
                            document.content(),
                            document.metadata(),
                            score
                    );
                })
                .filter(result ->
                        result.score() >= similarityThreshold)
                .sorted(Comparator
                        .comparingDouble(SearchResult::score)
                        .reversed())
                .limit(topK)
                .toList();
    }
}
