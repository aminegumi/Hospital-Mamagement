# AI-Assisted Hospital Management System

Educational desktop application for hospital management, combining JavaFX, JDBC/MySQL and a basic OpenAI API integration. Not intended for actual patient care or processing real patient data.

## Features
- Patient, physician, nurse, room, medical record, appointment and billing modules.
- JavaFX controllers and FXML views, DAO layer and database utilities.
- Chat interface using OkHttp and an OpenAI API request.

## Development
Inspect [pom.xml](pom.xml) and src/main/java/org/clinique/. Configure a local demo database and use environment variables for API credentials. Do not embed keys in source. Setup, database schema and model availability require verification.

## Limitations
The chat feature is a basic API integration, not a clinically validated assistant. Replace manual JSON construction with serialization, review error handling, secure credential storage and ensure all demonstration data is synthetic.
