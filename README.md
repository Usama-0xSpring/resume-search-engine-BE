# Resume Checker AI

Resume Checker AI is a full-stack Spring Boot and Angular application for learning and demonstrating modern AI-assisted hiring workflows.

It currently includes:

- `Architecture 1`: resume upload, text extraction, and structured AI analysis
- `Architecture 2`: resume-to-job matching with embeddings, cosine similarity, scoring, and LLM explanation
- `Architecture 3`: semantic resume search with PGVector-backed indexing and retrieval

## Core Capabilities

- Upload resumes in `PDF`, `DOCX`, and `TXT`
- Extract and persist resume text
- Generate structured resume analysis with Spring AI
- Create and manage job descriptions
- Match resumes against job descriptions using embeddings plus LLM reasoning
- Index resumes into PGVector for semantic search
- Search ranked candidates using natural language queries
- Use `OpenAI`, `Ollama`, or `Google Gemini` through Spring profiles
- Explore the complete flow through an Angular frontend

## Tech Stack

- Java 21
- Spring Boot 4.1
- Spring AI 2.0
- Spring Web
- Spring Data JPA
- PostgreSQL
- PGVector
- Angular 21
- Apache PDFBox
- Apache POI
- Spring Boot Actuator
- Docker Compose

## Architecture Coverage

### Architecture 1: Basic Resume Analyzer

- Resume upload API
- Local file storage
- PDF, DOCX, and TXT text extraction
- Structured resume analysis using Spring AI `ChatClient`
- Parsed JSON response persistence

### Architecture 2: Resume Matcher

- Job description management
- Resume and job embedding generation
- Cosine similarity scoring
- LLM-powered explanation and final scoring
- Ranked candidate matching results

### Architecture 3: Resume Search Engine

- Resume chunking
- Embedding generation for search indexing
- PGVector-based vector storage
- Semantic search with ranked candidate retrieval
- Search-focused frontend workflow

## Project Structure

```text
Resume Checker ai
|- docker
|- scripts
|- src/main/java/com/example/resumeanalyzer
|  |- config
|  |- controller
|  |- domain
|  |- dto
|  |- exception
|  |- integration/llm
|  |- repository
|  \- service
|- src/main/resources
|- docker-compose.yml
\- README.md

frontend
|- src/app/models
|- src/app/pages/dashboard
|- src/app/pages/jobs
|- src/app/pages/matches
|- src/app/pages/resumes
|- src/app/pages/search
|- src/app/services
\- proxy.conf.json
```

## Backend Modules

### Controllers

- `ResumeUploadController`
- `AnalysisController`
- `JobDescriptionController`
- `ResumeMatchController`
- `ResumeSearchController`

### Services

- `ResumeProcessingService`
- `TextExtractionService`
- `ResumeAnalysisService`
- `JobDescriptionService`
- `ResumeMatchService`
- `ResumeSearchIndexService`
- `ResumeSemanticSearchService`
- `EmbeddingService`
- `SimilarityService`
- `ScoreCalculationService`

### Persistence

- `resume_documents`
- `resume_analysis_records`
- `job_descriptions`
- `resume_match_records`
- `resume_search_vectors`

## Supported AI Providers

- `openai`
- `ollama`
- `google-genai`

Each provider has its own Spring profile:

- `application-openai.yml`
- `application-ollama.yml`
- `application-google-genai.yml`

The PGVector search layer is enabled through:

- `application-pgvector.yml`

## Local Setup

### 1. Use Java 21

If Maven is not already using Java 21:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### 2. Start PostgreSQL + PGVector

```powershell
docker compose up -d
```

Default local database configuration:

- host: `localhost`
- port: `5433`
- database: `resume_checker`
- username: `postgres`
- password: `root`

### 3. Set Active Profile and Environment Variables

Recommended active profiles:

- `google-genai,pgvector`
- `openai,pgvector`
- `ollama,pgvector`

Example for Gemini:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5433/resume_checker"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "root"
$env:GOOGLE_API_KEY = "your-key"
```

Example for OpenAI:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5433/resume_checker"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "root"
$env:OPENAI_API_KEY = "your-key"
```

Example for Ollama:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5433/resume_checker"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "root"
ollama pull llama3.1:8b
```

## Run the Backend

Using helper scripts:

```powershell
.\scripts\run-app.ps1 -Profile google-genai -EnablePgvector
```

Other examples:

```powershell
.\scripts\run-app.ps1 -Profile openai -EnablePgvector
.\scripts\run-app.ps1 -Profile ollama -EnablePgvector
```

Run tests:

```powershell
.\scripts\test.ps1
```

## Run the Frontend

The frontend lives in the sibling `frontend` directory and uses the helper scripts from the backend project.

Run Angular:

```powershell
.\scripts\run-frontend.ps1
```

Build Angular:

```powershell
.\scripts\build-frontend.ps1
```

Run frontend tests:

```powershell
.\scripts\test-frontend.ps1
```

Frontend URL:

- [http://localhost:4200](http://localhost:4200)

Backend URL:

- [http://localhost:8080](http://localhost:8080)

## REST API Overview

### Resume Upload and Analysis

```http
POST /api/v1/resumes
GET /api/v1/resumes
GET /api/v1/resumes/{resumeId}
POST /api/v1/resumes/{resumeId}/analysis
GET /api/v1/resumes/{resumeId}/analysis/latest
```

### Job Descriptions

```http
POST /api/job-descriptions
GET /api/job-descriptions
GET /api/job-descriptions/{jobDescriptionId}
```

### Resume Matching

```http
POST /api/job-descriptions/{jobDescriptionId}/match/{resumeId}
POST /api/job-descriptions/{jobDescriptionId}/match-all
GET /api/job-descriptions/{jobDescriptionId}/matches
GET /api/resumes/{resumeId}/matches
```

### Resume Search

```http
POST /api/resume-search/index/{resumeId}
POST /api/resume-search/index-all
DELETE /api/resume-search/index/{resumeId}
GET /api/resume-search/index/{resumeId}/status
POST /api/resume-search/search
```

### Monitoring

```http
GET /actuator/health
GET /actuator/info
GET /actuator/metrics
```

## Example End-to-End Flows

### Flow 1: Resume Analysis

1. Upload a resume.
2. Extract text from the document.
3. Save the resume and extracted text in PostgreSQL.
4. Send structured analysis prompt to the configured LLM.
5. Parse and store the structured result.
6. Render the analysis in Angular.

### Flow 2: Resume Matching

1. Upload and analyze resumes.
2. Create a job description.
3. Generate embeddings for resume text and job description text.
4. Calculate semantic similarity.
5. Ask the LLM for strengths, gaps, summary, and final scoring.
6. Save match history and ranked results.

### Flow 3: Resume Search

1. Upload resumes.
2. Chunk resume text for indexing.
3. Generate embeddings.
4. Store chunks in PGVector.
5. Search with a natural language query.
6. Return ranked candidates with similarity scores.

## Database Notes

- The application now uses `PostgreSQL` for relational persistence.
- `PGVector` is used for Architecture 3 semantic search storage.
- The vector store table is `resume_search_vectors`.
- Large text entity fields are mapped to PostgreSQL `text`.

## Frontend Pages

- `Dashboard`
- `Resumes`
- `Jobs`
- `Matches`
- `Search`

## Suggested Learning Path

1. Start with `ResumeUploadController` and `ResumeProcessingService`.
2. Follow the text extraction flow in `TextExtractionService`.
3. Read `ResumeAnalysisPromptBuilder` and `StructuredResponseParser`.
4. Follow `ResumeAnalysisService`.
5. Read `JobDescriptionService` and `ResumeMatchService`.
6. Inspect `EmbeddingService`, `SimilarityService`, and match scoring.
7. Read `ResumeSearchIndexService` and `ResumeSemanticSearchService`.
8. Open `frontend/src/app/services/resume-api.service.ts`.
9. Explore the Angular pages under `frontend/src/app/pages`.
10. Run all three flows from the browser.

## Quick Commands

Start database:

```powershell
docker compose up -d
```

Run backend:

```powershell
.\scripts\run-app.ps1 -Profile google-genai -EnablePgvector
```

Run frontend:

```powershell
.\scripts\run-frontend.ps1
```

Run backend tests:

```powershell
.\scripts\test.ps1
```

## Notes

- If you use pgAdmin, connect to PostgreSQL on port `5433`, not the local Windows PostgreSQL service on `5432`.
- If the app starts but tables are missing, verify the active datasource points to `resume_checker`.
- If Maven uses the wrong Java version, set `JAVA_HOME` to JDK 21 before running scripts.
