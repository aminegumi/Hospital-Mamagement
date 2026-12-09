# AI-Assisted Hospital Management System

Educational desktop application for hospital management, combining JavaFX, JDBC/MySQL and a basic OpenAI API integration. Not intended for actual patient care or processing real patient data.

## Features
- Patient, physician, nurse, room, medical record, appointment and billing modules.
- JavaFX controllers and FXML views, DAO layer and database utilities.
- Chat interface using OkHttp and an OpenAI API request.

## Development
Inspect [pom.xml](pom.xml) and src/main/java/org/clinique/. Configure a local demo database and use environment variables for API credentials. Do not embed keys in source. Setup, database schema and model availability require verification.

## Automated build

The [Maven build workflow](https://github.com/aminegumi/ai-hospital-management/actions/workflows/build.yml) uses JDK 23 and runs `mvn --batch-mode verify`. The chat client reads `OPENAI_API_KEY` from the process environment and serializes JSON using Jackson.

A successful Maven build does not verify the live API, database connectivity, or medical functionality. For local setup, use a synthetic demonstration database and set the API key privately in your shell.

## Limitations
The chat feature is a basic API integration, not a clinically validated assistant. Expand automated coverage, review error handling and ensure all demonstration data is synthetic.
