# inte_scout_frontend

A working Android app repository (Kotlin + Gradle) for the Inte Scout frontend.

## Summary

This repository contains the Android app module `app/` built with Gradle (Kotlin DSL). Use Android Studio or the Gradle wrapper to build and run the app.

## Quick start (Windows PowerShell)

- Open in Android Studio: File → Open... → select this folder.
- Build from terminal:

  .\gradlew.bat assembleDebug

- Install on a connected device / emulator:

  .\gradlew.bat installDebug

## TODO

Prioritized tasks and notes. Mark items done by editing this file (replace [ ] with [x]) or by filing an issue/PR.

- [ ] Rest client
- [ ] Suchanfrage bei ergebnissen anzeigen
- [ ] Add unit tests for core viewmodels
- [ ] Improve error handling and show user-friendly messages
- [ ] Add CI (GitHub Actions) to run lint and unit tests
- [ ] Create CONTRIBUTING.md and issue templates
- [ ] Document public APIs and data models

## How to mark tasks done

1. Edit this file and change the checkbox to `[x]` with a short note, or
2. Create an issue describing the task and reference it from a PR that resolves the issue.

## Next steps / suggestions

- Implement the REST client (Retrofit + OkHttp recommended). Add integration tests for network responses.
- Implement a UI showing the user's search query with results ("Suchanfrage bei ergebnissen anzeigen"). Consider accessibility and localization.
- Add proguard/consumer rules if preparing a release build.

If you'd like, I can also open a set of issues from the TODO list, add a basic Retrofit client skeleton, or create a CONTRIBUTING.md — tell me which you'd prefer next.
