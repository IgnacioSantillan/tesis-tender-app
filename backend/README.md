# TenderApp Backend

Minimal NestJS backend skeleton for TenderApp.

This backend is the API boundary between Android and infrastructure services such as Supabase and weather providers. Android must consume this API contract rather than Supabase internals.

## Local Setup

Dependencies are declared in `package.json` and locked in `package-lock.json`.

```bash
npm install
npm run start:dev
npm test
```

For local development, copy `.env.example` to `.env` and provide values through your shell or runtime. The backend loads `.env` through `dotenv/config`.

Push notification configuration is disabled by default:

```text
PUSH_PROVIDER=disabled
```

To prepare Firebase Cloud Messaging in a backend runtime, set:

```text
PUSH_PROVIDER=fcm
FIREBASE_PROJECT_ID=your-firebase-project-id
GOOGLE_APPLICATION_CREDENTIALS=/etc/secrets/firebase-service-account.json
```

Use Render secret files or runtime environment variables for Firebase Admin credentials. Do not commit Firebase service-account JSON.

After Android has registered a device token for the signed-in user, a protected push smoke can be executed with:

```text
POST /api/v1/notifications/test-push
Authorization: Bearer <supabase-access-token>
Content-Type: application/json

{
  "title": "TenderApp test",
  "body": "Push channel is ready."
}
```

The endpoint is intended for development/demo validation only. It sends a generic `SYSTEM_TEST` message and must not be used for domain notification orchestration.

Expected health endpoint after dependencies are installed and the server is running:

```text
GET /api/v1/health
GET /api/v1/health/supabase
```

Expected OpenAPI documentation endpoint:

```text
GET /api/v1/docs
```

Backend release readiness checklist:

```text
docs/09-implementation/backend/DEPLOY-001-Backend-Deployment-and-Release-Checklist.md
```

## Scope Notes

- Supabase client exists as an infrastructure adapter, but no domain endpoint uses it yet.
- Authentication boundary protects the current user profile endpoint.
- Washer persistence is connected through the backend Supabase adapter.
- Laundry load persistence is connected through a module-level Supabase data source backed by the centralized adapter.
- Weather endpoints use a mock provider; no external weather provider is connected yet.
- Drying prediction uses a rule-based backend calculator and mock weather data; no prediction persistence is implemented yet.
- Notification device registration persists Android FCM token metadata through the backend; a protected FCM test-send endpoint exists for smoke validation.
- Runtime errors are normalized through a global API error envelope.
- API shape must remain aligned with `docs/09-implementation/backend/API-001-Backend-API-Contract-Draft.md`.
- Supabase secret keys must never be hardcoded or committed. If a privileged key is exposed during a local spike, disable or delete it in Supabase before continuing integration.
