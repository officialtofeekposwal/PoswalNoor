# ANTIGRAVITY TEST REPORT

- **Tested App Commit:** `bcbceca` (branch `claude/v1-app`, docs commit `ac3dbf7` on top)
- **Round:** Real-device testing on Samsung Galaxy M36 5G (USB)
- **Device:** None detected (`adb devices -l` returned empty list after `adb kill-server` and `adb start-server`)

---

## Summary Table

| Task | Status | Measured vs Target |
| --- | --- | --- |
| 1. Install debug APK + log device info | **Not Run** | Samsung Galaxy M36 5G not detected in `adb devices -l` |
| 2. `connectedDebugAndroidTest` on real phone | **Not Run** | Blocked by Task 1 (no USB device attached) |
| 3. Cold start (`am start -W`, 10 runs) | **Not Run** | Blocked by Task 1 (no USB device attached) |
| 4. Quran list scroll jank (`gfxinfo`, ~20 swipes) | **Not Run** | Blocked by Task 1 (no USB device attached) |
| 5. Release (R8) full 114 download + time + `content.db` size | **Not Run** | Blocked by Task 1 (no USB device attached) |
| 6. Prayer alarms + Samsung battery state | **Not Run** | Blocked by Task 1 (no USB device attached) |
| 7. Permissions, 0 secrets, APK size | **Not Run** | Stopped immediately per instructions when phone was not visible in `adb devices` (note: previously PASS on `bcbceca` in report `d6ad7a7`: APK `2,231,068` bytes, `0` secrets, allowed permissions only) |

---

## Failures

None (blocked before test execution because the target physical phone is not visible to ADB).

---

## Commands Actually Run

```powershell
cd D:\Desktop\PoswalNoor\PoswalNoor-v3
git pull --rebase
git log -n 3 --oneline
D:\Android\Sdk\platform-tools\adb.exe devices -l
D:\Android\Sdk\platform-tools\adb.exe kill-server
D:\Android\Sdk\platform-tools\adb.exe start-server
D:\Android\Sdk\platform-tools\adb.exe devices -l
```

Both `adb devices -l` calls returned:
```text
List of devices attached
```

## Not Run (with Reason)
- **Tasks 1–7 (Real-device round):** Samsung Galaxy M36 5G was not visible in `adb devices -l` even after restarting the ADB daemon. Possible causes to check on the phone/PC:
  1. USB cable is charge-only or loose.
  2. **USB debugging** is turned off in Developer options.
  3. The **"Allow USB debugging?"** RSA prompt on the phone screen has not been accepted yet.
  4. USB mode is not set to File Transfer (MTP) / Samsung USB driver missing on Windows.
- **Macrobenchmark, Section 4b tools (`ocr`, `mobile-agent-testers`):** Held per instructions.

---

## Summary
- **Ready:** **NO** (Real-device verification on Samsung Galaxy M36 5G could not start because no device appeared in `adb devices -l`.)
