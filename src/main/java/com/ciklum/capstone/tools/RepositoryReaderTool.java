package com.ciklum.capstone.tools;

import dev.langchain4j.agent.tool.Tool;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RepositoryReaderTool {

    private final String basePath;

    public RepositoryReaderTool(String basePath) {
        this.basePath = basePath != null ? basePath : ".";
    }

    @Tool("Lists files and directories in a given relative path within the repository.")
    public String listFiles(String path) {
        Path targetPath = Paths.get(basePath, path != null ? path : "");
        if (!Files.exists(targetPath) || !Files.isDirectory(targetPath)) {
            return "Error: Path does not exist or is not a directory: " + targetPath;
        }

        try (Stream<Path> stream = Files.list(targetPath)) {
            return stream
                    .map(p -> "- " + p.getFileName().toString() + (Files.isDirectory(p) ? "/" : ""))
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            return "Error listing files: " + e.getMessage();
        }
    }

    @Tool("Returns a high-level tree overview of the repository directories (ignores deep files). Call this first on large projects to understand the architecture instantly!")
    public String getProjectTree() {
        Path targetPath = Paths.get(basePath);
        try (Stream<Path> stream = Files.walk(targetPath, 4)) {
            return stream
                    .filter(Files::isDirectory)
                    .map(p -> targetPath.relativize(p).toString())
                    .filter(s -> !s.isEmpty() && !s.contains(".git") && !s.contains("node_modules") && !s.contains("target") && !s.contains("build") && !s.contains("vendor"))
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            return "Error retrieving project tree: " + e.getMessage();
        }
    }

    @Tool("Reads the content of a specific file in the repository given its relative path.")
    public String readFileContent(String relativeFilePath) {
        Path targetPath = Paths.get(basePath, relativeFilePath);
        if (!Files.exists(targetPath) || !Files.isRegularFile(targetPath)) {
            return "Error: File does not exist: " + targetPath;
        }

        try {
            return Files.readString(targetPath);
        } catch (IOException e) {
            return "Error reading file: " + e.getMessage();
        }
    }
}
