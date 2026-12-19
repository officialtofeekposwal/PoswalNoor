# ANTIGRAVITY_REPORT.md

- **Tested commit:** `e26bf94` (app code `313cc35` + optional release signing + docs + `LICENSE`)
- **Branch:** `claude/v1-app`
- **Repository:** `officialtofeekposwal/PoswalNoor-v3`
- **Date:** 2026-12-19

## Summary Table

| # | Task | Status | Measured vs Target |
|---|------|--------|--------------------|
| 1 | `LICENSE` vs `https://www.gnu.org/licenses/gpl-3.0.txt` (ignore line endings) | **PASS (minor URL diff)** | Only 4 URL lines differ (`http://` legacy URLs in repo vs `https://` on `gnu.org`); 0 legal-text differences across 674 lines. Exact diff below. |
| 2 | Keystore env vars + signed `assembleRelease` + `apksigner verify` | **Not Run (stopped)** | All 4 env vars are **unset** (`False`) in Process, User, and Machine scopes: `POSWALNOOR_KEYSTORE=False`, `POSWALNOOR_STORE_PASSWORD=False`, `POSWALNOOR_KEY_ALIAS=False`, `POSWALNOOR_KEY_PASSWORD=False`. Stopped here per instructions. |
| 3 | Install signed release APK on emulator + More -> About + `AndroidRuntime:E = 0` | **Not Run** | Blocked by Task 2 (no signed APK yet). |
| 4 | GitHub CI on `e26bf94` | `in_progress` | Run `50499407708` (`docs: add GPL-3.0 LICENSE and README licence section`) was still `in_progress` at report time. Prior run `50498611449` (`a62e6f6`) = **success** (4m56s); `50496601885` (`f2a1ae3`) = **success** (5m9s). |
| 5 | Release on `officialtofeekposwal/PoswalNoor` | **Not Run (stopped after read-only check)** | Blocked by Task 2 (and note tag `v3.0.0` details below — moving it to a new commit would require a force-move). |

## Task 1: `LICENSE` Diff Details

Only 4 lines differ between `https://www.gnu.org/licenses/gpl-3.0.txt` and `LICENSE` (line endings normalized to LF):

```diff
@@ -3,3 +3,3 @@
- Copyright (C) 2007 Free Software Foundation, Inc. <https://fsf.org/>
+ Copyright (C) 2007 Free Software Foundation, Inc. <http://fsf.org/>
@@ -647,3 +647,3 @@
-    along with this program.  If not, see <https://www.gnu.org/licenses/>.
+    along with this program.  If not, see <http://www.gnu.org/licenses/>.
@@ -666,3 +666,3 @@
-<https://www.gnu.org/licenses/>.
+<http://www.gnu.org/licenses/>.
@@ -673,2 +673,2 @@
-<https://www.gnu.org/licenses/why-not-lgpl.html>.
+<http://www.gnu.org/philosophy/why-not-lgpl.html>.
```

Note: Line 4 (`http://fsf.org/`) is in the header just before the Preamble; lines 648, 667, and 674 are inside "How to Apply These Terms to Your New Programs". No substantive wording changes.

## Task 5: Existing `PoswalNoor` `v3.0.0` Release (Read-Only Inspection)

- **URL:** `https://github.com/officialtofeekposwal/PoswalNoor/releases/tag/v3.0.0`
- **Tag:** `v3.0.0` (annotated tag SHA `b1812223726c5495711ee7533216a499e8698340`) -> points to commit **`4aabc2b0c6713a5191856d4507e2e8ddb7b45874`** (same as `refs/heads/main`)
- **Author / tagger:** `officialtofeekposwal`
- **isDraft:** `false`
- **isPrerelease:** `false`
- **publishedAt:** `2026-12-19T09:23:42Z`
- **assets:** `[]` (empty — no APK attached)
- **Current body summary:** Documents `applicationId = com.poswal.noor`, `versionCode = 4`, `versionName = 3.0.0`, unsigned APK size `2,236,068` bytes, prayer times/alerts, Quran reader, offline download, search, notes, More/credits, minimal permissions, QuranEnc UNVERIFIED live API notice, and notes real phone / TalkBack / Macrobenchmark / license selection still open (needs updating for GPL-3.0 + signed APK).
- **Important tag note:** Because `v3.0.0` is already on commit `4aabc2b`, pointing `v3.0.0` at a new commit with `LICENSE` + signing changes would require **force-moving** the tag. Per instructions, do **not** force-move tags without owner confirmation (alternatives: keep tag at `4aabc2b` and only attach the signed APK + update release notes, or confirm creating `v3.0.1`).

## Device Used

- Not launched this round (stopped at Task 2 because keystore env vars are unset).

## Commands Run

```powershell
git pull --rebase origin claude/v1-app
git rev-parse --short HEAD
# Checked bool existence only (no values printed) in Process, User, and Machine scopes:
# POSWALNOOR_KEYSTORE, POSWALNOOR_STORE_PASSWORD, POSWALNOOR_KEY_ALIAS, POSWALNOOR_KEY_PASSWORD
curl.exe -fsSL --max-time 15 https://www.gnu.org/licenses/gpl-3.0.txt -o official_curl.txt
git diff --no-index --unified=1 official_norm.txt local_norm.txt
gh run list --repo officialtofeekposwal/PoswalNoor-v3 --limit 5
gh run view 50499407708 --repo officialtofeekposwal/PoswalNoor-v3 --json status,conclusion,displayTitle,headSha
gh release view v3.0.0 --repo officialtofeekposwal/PoswalNoor --json tagName,targetCommitish,author,isDraft,isPrerelease,publishedAt,url,assets,body
gh api repos/officialtofeekposwal/PoswalNoor/git/ref/tags/v3.0.0
gh api repos/officialtofeekposwal/PoswalNoor/git/tags/b1812223726c5495711ee7533216a499e8698340
gh api repos/officialtofeekposwal/PoswalNoor/git/ref/heads/main
```

## Not Run (with Reasons)

- **Task 2 (`assembleRelease` signed + `apksigner verify`):** All 4 keystore env vars are unset (`False`) in Process, User, and Machine environments on this PC.
- **Task 3 (emulator install of signed APK + About + `AndroidRuntime:E`):** Blocked by Task 2.
- **Task 5 (merge/tag/release update on `PoswalNoor`):** Blocked by Task 2, and moving existing tag `v3.0.0` off `4aabc2b` would require a force-move (needs owner decision).
- **Real phone (M36 5G), live TalkBack, Macrobenchmark, Hindi review, `bmgr`, `ocr`, `mobile-agent-testers`:** Remain open per project instructions.

## Ready

**Ready: NO (waiting on keystore env vars & tag decision)** — `LICENSE` matches GPL-3.0 except for 4 legacy `http://` URLs. Once the owner sets the 4 `POSWALNOOR_*` env vars on this PC and confirms whether to (a) keep tag `v3.0.0` on `4aabc2b` and attach the signed APK, or (b) bump to `v3.0.1` without force-moving any tag, Tasks 2, 3, and 5 can finish immediately.
