# MatchLens — AI Resume Match Scorer

MatchLens is a full-stack MVP that compares a candidate resume with a job description and returns a structured, evidence-led assessment. It is designed as a recruiter decision-support tool, not an automated hiring decision maker.

## Stack

- **Backend:** Java 21, Spring Boot 4, Maven
- **AI:** Google Gemini API with JSON-schema output
- **Document parsing:** PDFBox (PDF), Apache POI (DOCX), UTF-8 TXT
- **Frontend:** React 19, TypeScript, Vite, responsive CSS

React + TypeScript is the recommended frontend here: its component model is ideal for a review dashboard, while Vite keeps the local development setup fast and simple. The frontend deliberately never receives the Gemini API key.

## Architecture

```mermaid
flowchart LR
    UI["React + TypeScript UI"] -->|"multipart resume + job description"| API["Spring Boot API"]
    API --> PARSE["PDF / DOCX / TXT text extractor"]
    PARSE --> MATCH["Gemini generateContent API\nJSON schema"]
    MATCH --> API
    API -->|"scorecard JSON"| UI
```

The MVP processes the uploaded resume in memory and does not persist resumes or assessments. Resume and job-description text are sent to Gemini to generate the assessment.

## What is built

- Resume upload for text-based PDF, DOCX, and TXT files (10 MB maximum)
- Job-description input with client and API validation
- Gemini structured output: score, recommendation, matched/missing skills, evidence, concerns, and interview prompts
- Input isolation to reduce prompt-injection risk from resume/job text
- Guardrails that exclude protected characteristics from the assessment
- Responsive recruiter-facing interface and friendly API error handling

## Run it locally

### Prerequisites

- JDK 21 or newer
- Apache Maven 3.6.3 or newer
- Node.js 20 or newer
- A Gemini API key

Spring Boot 4 requires Java 17 or newer; this project uses Java 21. See the [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html).

### 1. Configure the backend

Create a Gemini API key in [Google AI Studio](https://aistudio.google.com/app/apikey). In a PowerShell terminal opened at the project folder, enter these commands in the same terminal that you will use to start the backend:

```powershell
cd backend
$env:GEMINI_API_KEY = "your_api_key_here"
$env:GEMINI_MODEL = "gemini-3.6-flash" # optional; use if the default model returns 503
$env:APP_CORS_ALLOWED_ORIGINS = "http://localhost:5173" # optional
mvn spring-boot:run
```

The backend defaults to `gemini-4-hydrogen`; setting `GEMINI_MODEL` as shown above selects `gemini-3.6-flash`, which worked as a fallback during local testing. If you see a Gemini `503 SERVICE_UNAVAILABLE`, stop the backend with `Ctrl+C`, set the fallback model in the same terminal, then run `mvn spring-boot:run` again. PowerShell environment variables remain set in that terminal until you close it.

Never put the API key in `frontend/`, browser code, or source control. See [Gemini API models](https://ai.google.dev/gemini-api/docs/models) for available models.

The API starts on `http://localhost:8080`. Verify it in another terminal with `curl.exe http://localhost:8080/api/v1/health`.

### 2. Start the frontend

In a second terminal:

```powershell
cd frontend
npm install # first run only
npm run dev
```

Open `http://localhost:5173`. To target a deployed API, set `VITE_API_BASE_URL` before running the frontend build.

## API

`POST /api/v1/matches` accepts `multipart/form-data`:

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `resume` | File | Yes | PDF, DOCX, or TXT; max 10 MB |
| `jobDescription` | Text | Yes | Max 30,000 characters |

Example:

```powershell
curl.exe -X POST "http://localhost:8080/api/v1/matches" `
  -F "resume=@C:\path\to\resume.pdf" `
  -F "jobDescription=We are seeking a Java backend engineer with Spring Boot and AWS experience."
```

The API returns `201 Created` and a result shaped like:

```json
{
  "overallScore": 78,
  "recommendation": "POTENTIAL_MATCH",
  "summary": "...",
  "matchedSkills": ["Java", "Spring Boot"],
  "missingSkills": ["AWS"],
  "strengths": ["..."],
  "concerns": ["..."],
  "interviewQuestions": ["..."]
}
```

## Before production

- Add authentication plus tenant/role-based access control.
- Store only the minimum data necessary, with consent, retention/deletion policies, encryption, and audit logs.
- Add OCR for scanned PDFs; the current parser supports text-based PDFs only.
- Create a labeled evaluation set; measure agreement with human reviewers and monitor false positives/negatives by job family.
- Keep humans accountable for hiring decisions, provide appeal/review paths, and have legal/privacy owners review the workflow for your operating regions.
- Add rate limiting, malware scanning, observability, retries, and a background queue for larger workloads.
