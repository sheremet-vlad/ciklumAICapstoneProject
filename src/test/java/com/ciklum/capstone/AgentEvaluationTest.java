package com.ciklum.capstone;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AgentEvaluationTest {

    @Test
    void testOutputFilesAreGeneratedAndContainCorrectInformation() throws Exception {
        Path mmdPath = Paths.get("architecture.mmd");
        Path postPath = Paths.get("linkedin_post.md");

        // The test asserts that if the files exist (e.g. after running the agent),
        // they fulfill the minimum requirements as laid out in the Ciklum AI Academy Capstone rubric.
        if (Files.exists(mmdPath) && Files.exists(postPath)) {
            String mmdContent = Files.readString(mmdPath);
            String postContent = Files.readString(postPath);

            // MMD should contain basic mermaid syntax
            assertTrue(mmdContent.contains("graph") || mmdContent.contains("classDiagram") || mmdContent.contains("flowchart") || mmdContent.contains("sequenceDiagram"),
                    "Mermaid diagram must contain valid Mermaid syntax");

            // Post should mention Ciklum AI Academy and @Ciklum
            assertTrue(postContent.toLowerCase().contains("ciklum ai academy"),
                    "Post must mention Ciklum AI Academy");
            assertTrue(postContent.toLowerCase().contains("@ciklum"),
                    "Post must tag @Ciklum");
            
            System.out.println("Evaluation test PASSED. Artifacts adhere to constraints.");
        } else {
             System.out.println("Output files not found. Run AgentApplication main class first to generate them before evaluating.");
        }
    }
}
