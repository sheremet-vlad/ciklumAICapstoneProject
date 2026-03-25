# Ciklum Auto-Architect Agent 🤖

This project is my Capstone assignment for the **Ciklum AI Academy**. 
It is a **Spring Boot** web application that acts as an autonomous Agentic AI system. Powered by **LangChain4j**, **Google Gemini 2.5 Flash**, and local text embeddings, it can dynamically clone any public GitHub repository (via JGit) and autonomously analyze the codebase to generate comprehensive documentation.

## Features
- **Web UI & Dynamic Cloning:** A stunning, glassmorphism UI where users can paste GitHub URLs. The `GitService` automatically clones the remote repo into a temporary space.
- **Data Contextualization (RAG):** The `RagKnowledgeBase` continuously streams `.java`, `.md`, and `.xml` files into an `InMemoryEmbeddingStore` using a lightweight local embedding model (`AllMiniLmL6V2`), requiring absolutely zero API fees for embeddings.
- **Tool-Calling Architecture:** The agent is given explicit tools (`RepositoryReaderTool`, `FileWriterTool`) to dynamically browse directories, read codebase logic, and save generated output.
- **Self-Reflective Reasoning:** Gemini 2.5 Flash reasons upon the RAG data to accurately summarize the project architecture, dependencies, and local setup requirements.

## How to Run

1. **Set your Google AI Studio Gemini API Key:**
   ```bash
   export GEMINI_API_KEY="your-api-key"
   ```

2. **Start the Spring Boot Web Server:**
   ```bash
   mvn clean spring-boot:run
   ```

3. **Access the application:**
   Open your browser to `http://localhost:8080`.
   Paste any repository URL (e.g., `https://github.com/langchain4j/langchain4j-examples`) and let the agent generate your architectural summary!

## Deliverables Included
- **Repository Code:** Fully commented and structured Maven app matching the Capstone prompt.
- **architecture.mmd:** High-level sequence and flow diagram of the system logic.
- **linkedin_post.md:** A short, authentic social media draft referencing the Ciklum AI Academy.
