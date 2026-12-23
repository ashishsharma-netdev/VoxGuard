# Development guide

## Requirements
- Android Studio stable, Android SDK, emulator or physical Android device.
- JDK 17+ (use the Gradle JDK configured by Android Studio).
- .NET 8 SDK.
- Docker Desktop or SQL Server.

## Android
Open `android/` in Android Studio, sync Gradle and run the `app` configuration. Package: `com.voxguard.app`; minimum API 26.

The client foundation includes Compose navigation, Room schema, DataStore settings, TTS helper, WorkManager reminder worker and an InCallService entry point. Actual cellular downlink recording is not guaranteed by Android public APIs and must be tested per device/OEM/carrier.

### Android API URL
The debug build defaults to `http://10.0.2.2:5201/`, which reaches the host computer from the standard Android emulator. For a physical phone, pass your development computer's LAN address:

```bash
./gradlew :app:assembleDebug -PvoxguardApiBaseUrl=http://192.168.1.25:5201/
```

Replace the example IP with your computer's LAN IP. The development API launch profile listens on port 5201 on network interfaces so a phone on the same LAN can reach it. Allow inbound TCP port 5201 in the computer firewall only on a trusted private network. The API has no authentication yet; do not expose this development endpoint to the internet or an untrusted network.

The debug manifest permits cleartext HTTP for local development only. The API skips HTTPS redirection in the Development environment so the emulator can reach the local HTTP endpoint; non-Development environments enforce HTTPS redirection. Use HTTPS for any deployed API.

The Inbox **Sync metadata** action sends voicemail metadata only. It never uploads or exposes the Android-private audio file path. Each local Room row derives a stable remote GUID so retrying the action does not create a second record. This first version performs a manual foreground sync; it does not yet track per-record sync state or run background retries.

## Backend
From `backend/VoxGuard.Api` run `dotnet restore` then `dotnet run`. Configure `ConnectionStrings__VoxGuard` for SQL Server. Development startup creates the schema. Replace development-only credentials; do not expose SQL Server publicly.

## Voicemail metadata API
- `POST /api/voicemails` accepts an optional `id` (GUID). Android generates a stable ID for a local voicemail and reuses it on every retry. The API returns the existing record when that ID has already been synced for the development user.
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
