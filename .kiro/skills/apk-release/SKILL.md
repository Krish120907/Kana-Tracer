---
name: apk-release
description: Use when preparing the signed release APK, versioning, or handling the keystore.
---

# APK release rules

- The user creates and backs up the keystore; the agent never generates or handles its secrets beyond wiring the build to use it.
- Never commit the keystore or signing credentials to the repository.
- Version the app deliberately (versionCode/versionName bumps per release) and record what changed.
- Release build must have R8 and resource shrinking enabled and meet the performance targets.
- Deliverables: source, README, unreviewed-content report, signed APK.
