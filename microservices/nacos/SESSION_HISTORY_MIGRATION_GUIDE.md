# Session History Migration Guide

This project already contains a built-in one-time migration path:

- source: MySQL tables `chat_session` and `chat_message`
- target: MongoDB database `medical_sessions`, collection `chat_sessions`
- trigger: `chat.history.migration.enabled=true` on `chat-service`

## Code path checked

- migration runner:
  `microservices/chat-service/src/main/java/com/medical/chat/migration/ChatHistoryMigrationRunner.java`
- import endpoint:
  `microservices/session-service/src/main/java/com/medical/session/controller/SessionController.java`
- import write logic:
  `microservices/session-service/src/main/java/com/medical/session/service/SessionService.java`

## What the migration does

1. `chat-service` reads all rows from MySQL `chat_session`, ordered by `create_time`.
2. For each session, it reads all rows from MySQL `chat_message`, ordered by `create_time`.
3. It calls `POST /session/import` on `session-service`.
4. `session-service` writes one Mongo document per session into `medical_sessions.chat_sessions`.
5. If a session id already exists in MongoDB, that session is skipped.

## Important limitations

1. The migration is additive, not overwrite-based.
   Existing Mongo sessions with the same `sessionId` are skipped.

2. Message `reasoning` is not migrated from MySQL.
   The current runner only sends:
   - `role`
   - `content`
   - `timestamp`

3. The migration runs on `chat-service` startup only when:

```yaml
chat:
  history:
    migration:
      enabled: true
```

## Recommended one-time procedure

### 1. Ensure `session-service` points to the correct MongoDB

Upload this file to Nacos first:

- `microservices/nacos/configs/session-service.yaml`

Verify the effective Mongo URI is the instance that should contain:

- database: `medical_sessions`
- collection: `chat_sessions`

### 2. Temporarily enable migration in Nacos `chat-service.yaml`

Add this block:

```yaml
chat:
  history:
    migration:
      enabled: true
```

### 3. Restart services in this order

1. `session-service`
2. `chat-service`

### 4. Watch `chat-service` logs

Expected success log:

```text
Completed MySQL -> MongoDB chat history migration. imported=..., skipped=...
```

If MySQL has no source data:

```text
No MySQL chat history found for MongoDB migration.
```

### 5. Disable the migration flag again

After one successful run, remove or set:

```yaml
chat:
  history:
    migration:
      enabled: false
```

Then restart `chat-service` once more.

## Fast validation checklist

After migration, verify:

1. MongoDB `medical_sessions.chat_sessions` is no longer empty.
2. Documents contain:
   - `_id`
   - `userId`
   - `title`
   - `messages`
   - `createdAt`
   - `updatedAt`
3. Frontend `GET /api/chat/sessions` returns non-empty data for the logged-in user.

## Suggested fallback if sessions still do not appear

If Mongo has data but the frontend is still empty, compare:

1. logged-in token `userId`
2. Mongo `chat_sessions.userId`

If they differ, the session list will still be empty.
