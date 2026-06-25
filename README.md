# Acme Store Support Bot

This project is an AI-powered customer support chatbot for Acme Store, built using **Spring Boot** and **Spring AI**. It leverages Retrieval-Augmented Generation (RAG) to provide accurate answers based on the store's knowledge base.


## 🏗 Architecture Overview

The system consists of three main layers:
1. **Frontend (Win95 Retro UI)**: A static HTML/CSS/JS frontend served by Spring Boot.
2. **Backend (Spring Boot + Spring AI)**: Orchestrates the RAG pipeline, handles document ingestion, and manages REST API requests.
3. **Infrastructure (Local Services)**: 
    *   **PostgreSQL + pgvector**: Stores document embeddings and performs similarity searches.
    *   **Ollama**: Runs local open-weights LLMs for both embedding generation and conversational AI.

### Architecture Diagram

```mermaid
graph TD
    %% Define styles
    classDef client fill:#e0f7fa,stroke:#006064,stroke-width:2px;
    classDef spring fill:#6db33f,stroke:#2e5c18,stroke-width:2px,color:#fff;
    classDef db fill:#336791,stroke:#1d3d57,stroke-width:2px,color:#fff;
    classDef llm fill:#f4a261,stroke:#e76f51,stroke-width:2px,color:#000;

    %% Nodes
    User["User Interface (HTML/JS)"]:::client
    ChatController["SupportChatController<br/>(REST API)"]:::spring
    IngestionService["RagIngestionService<br/>(Startup Job)"]:::spring
    PgVector[("PostgreSQL<br/>with pgvector")]:::db
    OllamaEmbed["Ollama Embedding<br/>(nomic-embed-text)"]:::llm
    OllamaChat["Ollama LLM<br/>(qwen2.5)"]:::llm
    Docs["store-policies.md<br/>(Local File)"]:::client

    %% Edges (Ingestion)
    Docs -.->|"Reads on startup"| IngestionService
    IngestionService -.->|"Generates embeddings"| OllamaEmbed
    IngestionService -.->|"Stores chunks & vectors"| PgVector

    %% Edges (Chat Flow)
    User -->|"POST /api/support/chat<br/>(Question)"| ChatController
    ChatController -->|"1. Embeds question"| OllamaEmbed
    ChatController -->|"2. Vector Search"| PgVector
    PgVector -->|"3. Returns Context"| ChatController
    ChatController -->|"4. Sends Prompt + Context"| OllamaChat
    OllamaChat -->|"5. Returns Answer"| ChatController
    ChatController -->|"6. HTTP Response"| User
```

## 🛠 Tech Stack
*   **Java 26**: Core runtime.
*   **Spring Boot 4.x**: Web application framework.
*   **Spring AI**: Simplifies integration with AI models and Vector databases.
*   **PostgreSQL (pgvector)**: Vector database for semantic search (running via Docker Compose).
*   **Ollama**: Local LLM execution.
    *   **Model**: `qwen2.5:1.5b` (Conversational Chat)
    *   **Embedding Model**: `nomic-embed-text` (Text chunk vectorization)

## 🔄 How It Works (The RAG Pipeline)

### 1. Ingestion Phase (`RagIngestionService`)
When the application starts, it reads the `store-policies.md` file from the classpath. It then splits the document into smaller, manageable chunks using a `TokenTextSplitter`. These chunks are sent to Ollama to generate vector embeddings (`nomic-embed-text`), which are then saved persistently into the PostgreSQL `vector_store` table.

### 2. Retrieval & Generation Phase (`SupportChatController`)
When a user asks a question via the retro UI:
1. The question is embedded into a vector.
2. Spring AI queries PostgreSQL to find the most semantically similar chunks of the store policies.
3. The retrieved chunks (context) are injected into a prompt alongside the user's original question.
4. The enriched prompt is sent to the local `qwen2.5` model via Ollama.
5. The LLM generates a well-reasoned answer strictly based on the provided context, which is returned to the user.

## 🚀 Getting Started
1. Ensure **Docker** is running (for PostgreSQL).
2. Ensure **Ollama** is running locally (`ollama serve`).
3. Make sure the models are pulled:
   ```bash
   ollama pull qwen2.5:1.5b
   ollama pull nomic-embed-text
   ```
4. Run the application:
   ```bash
   ./gradlew bootRun
   ```
5. Navigate to `http://localhost:8080` to interact with the bot!
