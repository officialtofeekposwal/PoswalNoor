# Database

Plan: two databases (`docs/PLAN.md`, "Database schema"). `content.db` (search index, can be deleted) exists since 2026-12-19 (built, not tested). `user.db` (the user's own data, backed up) exists.

## user.db (Room 2.8.5, `core/database`)
Version 1. Entity classes and DAO are in `core/database/src/main/java/com/poswal/noor/core/database/`.

| Table | Columns | Key |
| --- | --- | --- |
| `note` | `kind` (text, "quran"), `ref` (text, "surah:ayah"), `text`, `updated_at` (epoch milliseconds) | (`kind`, `ref`) |

- Not in `user.db` yet: `bookmark`, `reading_progress` (still in DataStore), `download_job`.
- Schema JSON: `core/database/schemas/` (created by the build; commit it).
- Migrations: none yet (version 1). Before changing a table, raise the version, write a migration and keep the old schema JSON for the migration test.
- Backup: `app/src/main/res/xml/backup_rules.xml` and `data_extraction_rules.xml` include `user.db` only. Open point: the write-ahead log file `user.db-wal` (see `docs/UNTESTED.md`).

## content.db (Room 2.8.5, `core/database`, built 2026-12-19, not tested)
Version 1. Only the search index for now. Not backed up (backup rules list `user.db` only). A version change drops it (`fallbackToDestructiveMigration(true)`) and the app builds it again from the Quran cache files, so there are no migrations to write.

| Table | Columns | Key |
| --- | --- | --- |
| `search_ayah` | `id`, `translation_key`, `translation_version`, `surah`, `ayah`, `arabic_norm` (Arabic without harakat, see `SearchText`), `translation_norm` | `id`; unique (`translation_key`, `translation_version`, `surah`, `ayah`) |
| `search_ayah_fts` | FTS4 over `arabic_norm` and `translation_norm`, tokenizer `unicode61`, external content of `search_ayah` (Room makes the triggers) | rowid = `search_ayah.id` |
| `search_indexed` | `translation_key`, `translation_version`, `surah`, `indexed_at` | (`translation_key`, `translation_version`, `surah`) |

- The text shown in results is read from the Quran cache files, not from this database ("one copy of the text").
- Rows are written per surah in one transaction: delete the surah's old rows, plain insert, mark indexed. REPLACE is not used for `search_ayah` because it would skip the triggers that keep the FTS table in step.
- Schema JSON for `ContentDatabase` is created by the build in `core/database/schemas/`. Cloud workspace cannot build; it has to be committed from a machine that has built (see `brief.md`).

## Where the code reads and writes
`NoteStore` (`core/data`): `RoomNoteStore` for the app, `InMemoryNoteStore` for development and tests.
`SearchRepository` (`core/data`): `sync` fills the index from saved surahs, `search` reads hits. Pure helpers `SearchText` and `SearchQuery` are in `core/model`.
