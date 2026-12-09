# Hospital Management — Engineering Demo

Educational JavaFX/JDBC application with historical patient, staff, room, medical record, appointment and billing screens. The default launcher is now an isolated engineering assistant with two fixed fictional software scenarios. Do not use real patient data or this application for clinical decisions.

## Run the standalone demo

With JDK 23 and Maven:

```bash
mvn clean verify
mvn javafx:run
```

No database or key is needed. The assistant labels deterministic offline responses separately from provider responses and fallback results. The historical arbitrary-text chat is retired. Optional live integration requires CLINIC_DEMO_LLM_ENABLED=true, OPENAI_API_KEY and CLINIC_DEMO_MODEL in the process environment. Only predefined software prompts are transmitted; no account or record is passed. The provider path is tested with a mock, not a live API.

## Historical application

The historical UI is retained for code review and may be launched using `mvn javafx:run -Djavafx.args=--legacy-admin` only with a disposable synthetic MySQL database. Configure CLINIC_DB_URL, CLINIC_DB_USER and CLINIC_DB_PASSWORD in the local environment. The historical database schema is not supplied or validated. Login uses a parameterized query; staff roles are disabled because the historical screens do not isolate permissions. Historical plaintext password storage and other DAO/authorization limitations remain. Never use real data or reuse credentials. Previously committed credentials, if used elsewhere, must be rotated.

## Validation

Maven tests cover offline behavior, fixed prompt selection, response parsing, malformed responses and failure fallback. The build workflow runs Maven verify. [Verified Maven run](https://github.com/aminegumi/ai-hospital-management/actions/runs/48355265771): four tests passed, zero failures, errors or skips; [PR #3](https://github.com/aminegumi/ai-hospital-management/pull/3) merged. The JavaFX window itself has not been exercised by automated GUI tests. This is a focused engineering demo; the historical full application and clinical functionality are not verified.
