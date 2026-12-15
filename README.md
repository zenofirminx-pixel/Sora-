# Sora Android

Standalone Android client for the SoraChat backend. Package: `com.sorachat.app`.

## Implemented
- Kotlin + Jetpack Compose, dark visual theme and blue accent.
- Independent Firebase Authentication wiring (email/password sign-in, sign-up, sign-out, ID token retrieval).
- Retrofit client for `GET /api/sora/health`, authenticated chat, conversation list and message history.
- Backend attachment DTO exactly `{ name, mimeType, type, data }`; client validates JPEG/PDF/TXT/DOCX and 3 MiB before base64 encoding.
- Local language preference with all ten requested languages; selected language is sent as `language`.
- Native Compose text rendering for plain Markdown-like text, headings, and list markers (not a full CommonMark/LaTeX renderer yet).
- GitHub Actions workflow builds a debug APK and uploads it as an artifact.

## Firebase setup required before authentication can work
Create a **separate Firebase project for Sora**, register Android app `com.sorachat.app`, and enable Email/Password Authentication. Add its Android API key, Firebase App ID and Project ID in `app/build.gradle.kts` fields `FIREBASE_API_KEY`, `FIREBASE_APP_ID`, and `FIREBASE_PROJECT_ID`. These are client configuration values, not Firebase Admin credentials. Do not add service-account JSON or OpenRouter keys to this app.

The Firebase project values were not included in the supplied backend archive, so the app deliberately does not reuse Pal Messenger's Firebase configuration. Until configured, sign-in displays a setup message.

## Backend contract verified from supplied `soraChat/`
- Health: `GET /api/sora/health` (public).
- Chat: `POST /api/sora/chat`, protected by `Authorization: Bearer <Firebase ID token>`; body supports `conversationId?`, `message`, `history?`, `language?`, `attachment?`.
- Conversations: `GET /api/sora/conversations` (protected; `{ conversations: [...] }`).
- Messages: `GET /api/sora/conversations/:conversationId/messages` (protected; `{ messages: [...] }`).
- Attachment shape and allowed MIME types are enforced by `routes/chatRoutes.js`; service enforces 3 MiB and validates file signatures / extracts document text.

## Backend environment discrepancy to harmonize later
The README documents `SORACHAT_FIREBASE_SERVICE_ACCOUNT_BASE64`, `SORACHAT_OPENROUTER_API_KEY_*`, `SORACHAT_OPENROUTER_MODEL`; `config/env.js` actually reads `SORACHAT_FIREBASE_SERVICE_ACCOUNT_KEY_BASE64`, `OPENROUTER_API_KEY_*` / `OPENROUTER_API_KEY` / `OPENAI_API_KEY`, and `OPENAI_MODEL`. Runtime code currently wins. This Android project does not contain or modify backend files.

## Build
GitHub Actions uses JDK 17 and Gradle 8.9 to run `gradle :app:assembleDebug`. No local Gradle build was run. A successful workflow will publish `sora-debug-apk`.
