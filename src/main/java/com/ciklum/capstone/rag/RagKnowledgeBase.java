package com.ciklum.capstone.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2q.AllMiniLmL6V2QuantizedEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class RagKnowledgeBase {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    public RagKnowledgeBase() {
        this.embeddingStore = new InMemoryEmbeddingStore<>();
        // Uses the embedded local model, no API key required for context searches!
        this.embeddingModel = new AllMiniLmL6V2QuantizedEmbeddingModel();
    }

    public void ingestProject(String basePath) {
        Path projectPath = Paths.get(basePath);
        System.out.println("Ingesting project files from " + basePath);

        try (Stream<Path> paths = Files.walk(projectPath)) {
            List<Document> documents = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.endsWith(".java") || name.endsWith(".xml") || name.endsWith(".md");
                    })
                    .filter(p -> {
                        String pathStr = p.toString();
                        return !pathStr.contains("target") && !pathStr.contains("build") && !pathStr.contains("node_modules") 
                            && !pathStr.contains(".git") && !pathStr.contains(".idea") && !pathStr.contains("dist") 
                            && !pathStr.contains("vendor") && !pathStr.contains("out");
                    })
                    .map(p -> {
                        try {
                            String content = Files.readString(p);
                            return Document.from(content, Metadata.from("source", p.toString()));
                        } catch (Exception e) {
                            System.err.println("Could not read " + p);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .toList();

            var splitter = DocumentSplitters.recursive(1000, 100);
            List<TextSegment> segments = splitter.splitAll(documents);

            System.out.println("Ingested " + segments.size() + " text segments.");

            if (!segments.isEmpty()) {
                embeddingStore.addAll(embeddingModel.embedAll(segments).content(), segments);
            }
        } catch (Exception e) {
            System.err.println("Error ingesting project: " + e.getMessage());
        }
    }

    public ContentRetriever getContentRetriever() {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(5)
                .minScore(0.5) // Slightly lower for local minilm
                .build();
    }
}
