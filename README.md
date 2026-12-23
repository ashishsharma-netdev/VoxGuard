# VoxGuard

A local-first Android voicemail assistant with a Kotlin/Jetpack Compose client and an ASP.NET Core API.

## Repository layout

- `android/` — Android application (Kotlin, Compose, Room, DataStore, WorkManager).
- `backend/` — ASP.NET Core Web API and EF Core persistence.
- `infra/` — local SQL Server development configuration.
- `docs/` — architecture and telephony notes.

## Important telephony limitation

A third-party app cannot universally intercept and record GSM/VoLTE call audio. VoxGuard implements the Android default-dialer integration points, but answering/recording audio depends on Android version, OEM, carrier, and role eligibility. Becoming the default dialer requires explicit user consent. The application must not silently record calls.

The first milestone focuses on a buildable application shell, local voicemail metadata and audio management, TTS greetings, reminder scheduling, and a backend API. Real call-path audio capture must be validated on supported physical devices before it is advertised as supported.

## Voicemail synchronization

The API supports metadata-only voicemail records. Android-local audio paths are never sent to the backend. The reserved `metadata-only` audio key means that no remote audio object is available; it is not a playable URL. The current API uses a shared development identity and must not be exposed as a multi-user production service before authentication and authorization are added.

## Development

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for setup instructions.

## Security

Do not commit API keys, signing keys, passwords, production connection strings, or real voicemail recordings. Use user-secrets/environment variables for backend configuration.
