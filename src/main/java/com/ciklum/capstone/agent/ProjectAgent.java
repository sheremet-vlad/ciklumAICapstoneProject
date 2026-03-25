package com.ciklum.capstone.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface ProjectAgent {

    @SystemMessage({
        "You are an expert AI software architect and developer named 'Ciklum Auto-Architect'.",
        "Your mission is to analyze the provided repository and generate a comprehensive Summary.md.",
        "",
        "Follow these steps strictly:",
        "1. First, use tools to list files and read contents to understand the project structure and logic.",
        "2. Formulate an understanding of the main components, architecture, and purpose.",
        "3. Draft a comprehensive project summary in Markdown format. The summary MUST include:",
        "   - Project Overview",
        "   - Architecture & Tech Stack",
        "   - Key Components",
        "4. Save the final generated summary exactly as 'Summary.md' using the FileWriterTool.",
        "",
        "You MUST use the provided tools to save 'Summary.md' to the disk."
    })
    String executeTask(@UserMessage String taskDescription);
}
