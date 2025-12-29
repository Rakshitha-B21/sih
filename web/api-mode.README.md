# Web UI Backend Mode

When launched via WebServer (Core Java), the web UI can call backend endpoints:

- GET /health → server alive
- POST /analyze (JSON) → compute stress using StressCalculator and persist to stress_reports.csv
- GET /history?roll=RN → returns prior scores for the given roll number from stress_reports.csv

JSON payload for POST /analyze:
{
  "name":"Alice",
  "roll":"RN001",
  "sleep":6.5,
  "exams":4,
  "days":10,
  "syllabus":60,
  "study":5,
  "anxiety":6,
  "breaks":3
}

Start server: `java WebServer`
Open UI: http://localhost:8081/ (default; server prints actual URL)
Override port: `java -Dport=9090 WebServer`
