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

## Local SQL Server
Run `docker compose -f infra/docker-compose.yml up -d`. The compose password is a development placeholder. Change it before use.

## Build
```bash
cd backend/VoxGuard.Api
dotnet build
```
Android build validation is performed in Android Studio with the installed SDK.
