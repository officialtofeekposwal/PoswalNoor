# Database

Plan: two databases (`docs/PLAN.md`, "Database schema"). `content.db` (cache, can be deleted) is not built yet. `user.db` (the user's own data, backed up) exists.

## user.db (Room 2.8.5, `core/database`)
Version 1. Entity classes and DAO are in `core/database/src/main/java/com/poswal/noor/core/database/`.

| Table | Columns | Key |
| --- | --- | --- |
| `note` | `kind` (text, "quran"), `ref` (text, "surah:ayah"), `text`, `updated_at` (epoch milliseconds) | (`kind`, `ref`) |

- Not in `user.db` yet: `bookmark`, `reading_progress` (still in DataStore), `download_job`.
- Schema JSON: `core/database/schemas/` (created by the build; commit it).
- Migrations: none yet (version 1). Before changing a table, raise the version, write a migration and keep the old schema JSON for the migration test.
- Backup: `app/src/main/res/xml/backup_rules.xml` and `data_extraction_rules.xml` include `user.db` only. Open point: the write-ahead log file `user.db-wal` (see `docs/UNTESTED.md`).

## Where the code reads and writes
`NoteStore` (`core/data`): `RoomNoteStore` for the app, `InMemoryNoteStore` for development and tests.
