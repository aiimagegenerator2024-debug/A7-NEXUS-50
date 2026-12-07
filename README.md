# A7 NEXUS 50 — cloud-build launcher prototype v0.3

Native Android launcher prototype intended for Samsung Galaxy Tab A7 Lite (SM-T220).

## v0.3 changes
- App drawer now displays installed application icons alongside names.
- Retains live device clock/date, app filtering, app launching, HOME intent and GitHub Actions build workflow.

## Build in GitHub Actions
1. Create a new GitHub repository.
2. Upload the contents of this folder to the repository's `main` branch.
3. Open **Actions** and select **Build NEXUS 50 APK**.
4. Run the workflow.
5. Download the `nexus50-debug-apk` artifact from the completed workflow.

## Important limitations
- This is an early prototype, not a complete commercial launcher or custom ROM.
- It has not yet been compiled or tested on a physical SM-T220.
- `QUERY_ALL_PACKAGES` is used for a conventional full app drawer. Google Play distribution is subject to package-visibility policy; this prototype is intended for private testing.
- Adaptive icon assets, persistent preferences, widgets, gestures, wallpaper selection and production-quality responsive layouts remain future work.
- Review and test the APK before setting it as the default home app.
