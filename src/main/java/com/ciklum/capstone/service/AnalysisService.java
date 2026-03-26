package com.ciklum.capstone.service;

import com.ciklum.capstone.agent.ProjectAgent;
import com.ciklum.capstone.rag.RagKnowledgeBase;
import com.ciklum.capstone.tools.FileWriterTool;
import com.ciklum.capstone.tools.RepositoryReaderTool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class AnalysisService {

    @Value("${gemini.api.key:}")
    private String apiKeyFromProps;

    public String analyzeRepository(String projectDir) throws Exception {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = apiKeyFromProps;
        }
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("GEMINI_API_KEY environment variable is not set. Please provide it.");
        }

        System.out.println("Initializing Ciklum Auto-Architect Agent for path: " + projectDir);

        RagKnowledgeBase rag = new RagKnowledgeBase();
        rag.ingestProject(projectDir);

        ChatLanguageModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-2.5-flash")
                .temperature(0.0)
                .timeout(java.time.Duration.ofMinutes(5))
                .build();

        RepositoryReaderTool readerTool = new RepositoryReaderTool(projectDir);
        FileWriterTool writerTool = new FileWriterTool(projectDir);

        ProjectAgent agent = AiServices.builder(ProjectAgent.class)
                .chatLanguageModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(100)) // Increased drastically for big projects
                .tools(readerTool, writerTool)
                .contentRetriever(rag.getContentRetriever())
                .build();

        System.out.println("Agent initialized. Starting autonomous task execution...");
        
        try {
            String agentExecutionResult = agent.executeTask(
                    "Analyze this repository structure. Extract context to build a comprehensive markdown summary of the project. In the start add local setup guide. " +
                    "Make sure to save it exactly as 'Summary.md' using your tool."
            );
            System.out.println("Agent execution finished.");

            Path summaryPath = Paths.get(projectDir, "Summary.md");
            if (Files.exists(summaryPath)) {
                return Files.readString(summaryPath);
            } else {
                return "Analysis completed, but Summary.md was not explicitly saved. Agent response:\n\n" + agentExecutionResult;
            }
        } catch (Exception e) {
            throw new RuntimeException("Agent execution error: " + e.getMessage(), e);
        }
    }
}
