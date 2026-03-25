package com.ciklum.capstone.controller;

import com.ciklum.capstone.service.AnalysisService;
import com.ciklum.capstone.service.GitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final GitService gitService;
    private final AnalysisService analysisService;

    public AnalysisController(GitService gitService, AnalysisService analysisService) {
        this.gitService = gitService;
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeRepository(@RequestBody Map<String, String> payload) {
        String urlOrPath = payload.get("url");
        if (urlOrPath == null || urlOrPath.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "URL or Path is required."));
        }

        try {
            // 1. Clone remote or resolve local path
            String targetPath = gitService.cloneOrResolvePath(urlOrPath);

            // 2. Analyze repository
            String result = analysisService.analyzeRepository(targetPath);

            // 3. Return successfully generated markdown
            return ResponseEntity.ok(Map.of("summary", result));
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid input provided: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Unknown error occurred."));
        }
    }
}
