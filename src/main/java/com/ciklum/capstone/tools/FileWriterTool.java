package com.ciklum.capstone.tools;

import dev.langchain4j.agent.tool.Tool;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileWriterTool {

    private final String basePath;

    public FileWriterTool(String basePath) {
        this.basePath = basePath != null ? basePath : ".";
    }

    @Tool("Saves the generated architecture diagram strictly exactly as provided to a specified filename (e.g., 'architecture.mmd').")
    public String saveArchitectureDiagram(String filename, String content) {
        return saveFile(filename, content);
    }

    @Tool("Saves the generated social post strictly exactly as provided to a specified filename (e.g., 'linkedin_post.md').")
    public String saveSocialPost(String filename, String content) {
        return saveFile(filename, content);
    }

    private String saveFile(String filename, String content) {
        Path targetPath = Paths.get(basePath, filename);
        try {
            Files.writeString(targetPath, content);
            return "Successfully saved content to " + filename;
        } catch (IOException e) {
            return "Error saving file: " + e.getMessage();
        }
    }
}
