## Java RAG Microservice

Spring Boot AI service with full RAG pipeline using PGVector.

### What makes this special
- **Java RAG** — extremely rare combination in the market
- **PGVector** — uses existing PostgreSQL as vector DB (no new infrastructure)
- **Spring AI 1.0** — latest framework (2024)
- **Combined service** — Chat + Loan Analysis + RAG in one microservice

### Architecture
User → REST API → Smart Router
├── Policy question → PGVector search → Context → Claude → Answer + Sources
└── General question → Claude directly → Answer

### Tech Stack
Java 21, Spring Boot 3.3, Spring AI 1.0, PostgreSQL + pgvector,
Apache PDFBox, Claude claude-opus-4-5

### All Endpoints
POST /api/rag/ask          - Ask policy questions with source references
POST /api/rag/upload       - Upload and index new PDF documents
POST /api/chat             - General banking assistant
POST /api/loan/analyze     - Loan eligibility analysis
POST /api/conversation/start + chat - Stateful conversation with memory