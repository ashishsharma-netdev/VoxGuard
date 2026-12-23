# Development guide

## Requirements
- Android Studio stable, Android SDK, emulator or physical Android device.
- JDK 17+ (use the Gradle JDK configured by Android Studio).
- .NET 8 SDK.
- Docker Desktop or SQL Server.

## Android
Open `android/` in Android Studio, sync Gradle and run the `app` configuration. Package: `com.voxguard.app`; minimum API 26.

The client foundation includes Compose navigation, Room schema, DataStore settings, TTS helper, WorkManager reminder worker and an InCallService entry point. Actual cellular downlink recording is not guaranteed by Android public APIs and must be tested per device/OEM/carrier.

## Backend
From `backend/VoxGuard.Api` run `dotnet restore` then `dotnet run`. Configure `ConnectionStrings__VoxGuard` for SQL Server. Development startup creates the schema. Replace development-only credentials; do not expose SQL Server publicly.

## Voicemail metadata API
- `POST /api/voicemails` accepts an optional `id` (GUID). Android should generate it deterministically for a local voicemail and reuse it on every retry. The API returns the existing record when that ID has already been synced for the development user.
- `audioObjectKey` may be omitted for metadata-only sync. The API stores the reserved value `metadata-only`; this is **not** a media URL or a real audio storage key. Local Android file paths must never be sent to the backend.
- This endpoint currently uses the shared `development-user` identity. It is development-only and is not safe for multiple real users until authentication and user-scoped authorization are implemented.

## Local SQL Server
Run `docker compose -f infra/docker-compose.yml up -d`. The compose password is a development placeholder. Change it before use.

## Build
```bash
cd backend/VoxGuard.Api
dotnet build
```
Android build validation is performed in Android Studio with the installed SDK.
