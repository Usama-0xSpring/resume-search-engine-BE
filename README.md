# Resume Analyzer with Spring Boot, Spring AI, and Angular

This project is a learning-focused full-stack application based on your architecture:

- Spring Boot backend for upload, extraction, persistence, and AI orchestration
- Spring AI integration for structured resume analysis
- Angular frontend for practicing the complete browser-to-LLM flow
- PostgreSQL for application persistence
- PGVector for semantic search storage
- Actuator for health and metrics

## What You Learn

- Spring Boot 4 application structure
- Multipart file upload handling
- Text extraction from `PDF`, `DOCX`, and `TXT`
- Layered service design
- Persistence with Spring Data JPA and PostgreSQL
- Spring AI prompt design and structured output parsing
- Angular standalone components, routing, and typed HTTP integration
- Full-stack local development with a backend API and frontend proxy

## Architecture Mapping

Backend mapping:

- `REST API Layer`
  - `ResumeUploadController`
  - `AnalysisController`
- `Service Layer`
  - `ResumeProcessingService`
  - `TextExtractionService`
  - `ResumeAnalysisService`
- `LLM Integration Layer`
  - `ResumeAnalysisPromptBuilder`
  - `SpringAiResumeAnalyzerClient`
  - `StructuredResponseParser`
- `File Storage`
  - `FileStorageService`
- `Application Database`
  - `ResumeDocument`
  - `ResumeAnalysisRecord`

Frontend mapping:

- `Angular UI`
  - `DashboardComponent`
  - `ResumeApiService`
  - typed models in `frontend/src/app/models`

## Tech Stack

- Java 21
- Spring Boot 4.1
- Spring AI 2.0
- Angular 21
- Spring Web
- Spring Data JPA
- PostgreSQL
- Spring Boot Actuator
- Apache PDFBox
- Apache POI

## Project Structure

```text
src/main/java/com/example/resumeanalyzer
|- config
|- controller
|- domain
|- dto
|- exception
|- integration/llm
|- repository
\- service

frontend
|- src/app/models
|- src/app/pages/dashboard
|- src/app/services
\- proxy.conf.json
```

## Supported AI Providers

- `openai`
- `ollama`
- `google-genai`

Each provider has its own Spring profile:

- `application-openai.yml`
- `application-ollama.yml`
- `application-google-genai.yml`

## Before You Run

### 1. Use Java 21 for Maven

On this machine, Maven was pointing to Java 11 by default, but this project targets Java 21.

Use:

```powershell
.\scripts\test.ps1
.\scripts\run-app.ps1 -Profile ollama
```

Or set it manually:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### 2. Start PostgreSQL

Run the local database:

```powershell
docker compose up -d
```

This starts PostgreSQL with the `vector` extension enabled and uses:

- database: `resume_checker`
- username: `postgres`
- password: `root`
- host port: `5433`

### 3. Pick an AI Provider

#### Option A: Ollama

Best for local learning and zero API cost.

```powershell
ollama pull llama3.1:8b
.\scripts\run-app.ps1 -Profile ollama
```

#### Option B: OpenAI

```powershell
$env:OPENAI_API_KEY = "your-key"
.\scripts\run-app.ps1 -Profile openai
```

#### Option C: Gemini

```powershell
$env:GOOGLE_API_KEY = "your-key"
.\scripts\run-app.ps1 -Profile google-genai
```

### 4. Run the Angular Frontend

The machine's default Node installation is too old for modern Angular, so the frontend uses the bundled Codex Node runtime through helper scripts.

Run the frontend:

```powershell
.\scripts\run-frontend.ps1
```

Build the frontend:

```powershell
.\scripts\build-frontend.ps1
```

Run frontend tests:

```powershell
.\scripts\test-frontend.ps1
```

The Angular dev server runs on `http://localhost:4200` and proxies `/api` plus `/actuator` to the Spring Boot backend at `http://localhost:8080`.

## API Endpoints

```http
POST /api/v1/resumes
GET /api/v1/resumes
GET /api/v1/resumes/{resumeId}
POST /api/v1/resumes/{resumeId}/analysis
GET /api/v1/resumes/{resumeId}/analysis/latest
GET /actuator/health
GET /actuator/info
GET /actuator/metrics
```

## Example Workflow

1. Upload a resume from Angular.
2. Angular sends it to the Spring Boot upload endpoint.
3. The backend stores the file locally and extracts text.
4. The extracted text is stored in PostgreSQL.
5. Spring AI sends a structured prompt to the configured LLM.
6. The response is parsed and persisted.
7. Angular fetches and renders the structured result.

## Suggested Learning Path

1. Read `ResumeUploadController` and `ResumeProcessingService`.
2. Follow `FileStorageService` and `TextExtractionService`.
3. Open the extractor implementations for `PDF`, `DOCX`, and `TXT`.
4. Read `ResumeAnalysisPromptBuilder`.
5. Read `SpringAiResumeAnalyzerClient`.
6. Read `StructuredResponseParser`.
7. Follow `ResumeAnalysisService`.
8. Open `frontend/src/app/services/resume-api.service.ts`.
9. Open `frontend/src/app/pages/dashboard/dashboard.component.ts`.
10. Run both apps together and exercise the full flow in the browser.

## Good Next Enhancements

- Docker Compose for backend plus database
- Authentication with Spring Security
- User accounts and saved resume history
- Job description matching
- Async processing with queues
- Prompt evaluation tests

## Quick Commands

Backend tests:

```powershell
.\scripts\test.ps1
```

Run backend with Ollama:

```powershell
.\scripts\run-app.ps1 -Profile ollama
```

Run frontend:

```powershell
.\scripts\run-frontend.ps1
```
