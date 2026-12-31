---
name: android-performance
description: Use when optimising the app: R8 config, profiling startup or frame rate, keeping APK size down, or adding a Baseline Profile.
---

# Android performance rules

- Targets: release APK under 15 MB, cold start under 1.5 s, 60 fps while drawing, memory under 120 MB.
- Enable R8 and resource shrinking in release builds.
- Load content JSON only when needed and off the main thread.
- No custom fonts or large images.
- Add a Baseline Profile.
- Save progress atomically and off the main thread.
- Measure against the targets with profiling tools before claiming a budget is met; report the numbers.
