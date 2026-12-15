# Note 3 Android

A Kotlin Android landscape whiteboard starter project inspired by the uploaded Note 3 teaching-software screenshots.

## Target
- Samsung Galaxy Tab SM-X216B
- Android API 24+
- JDK 17
- Android Gradle Plugin 8.6.1
- Kotlin 2.0.21

## Current working foundation
- Landscape full-screen workspace with green canvas and dark Treasure Box sidebar
- Subject categories: Chemistry, Physics, Math, English
- Subject tool tiles
- Freehand pen, eraser, selection and movable labelled objects
- Background choices
- Page creation and navigation
- Undo/redo for strokes
- Built-in arithmetic calculator
- Starter periodic-table picker and function tool entry

## Build locally
Install Android Studio with Android SDK 35 and JDK 17, open this folder, allow Gradle sync, then run the `app` configuration.

Or from the project root:
```bash
gradle :app:assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions
Push this project to a GitHub repository. The workflow `.github/workflows/build-apk.yml` builds the debug APK on pushes to `main`/`master` and on manual workflow dispatch. Download it from the workflow run's Artifacts section.

## Important scope note
This is the first runnable foundation, not yet a complete clone of every proprietary Note 3 feature. The uploaded screenshots are used as visual references. Further modules (real circuit simulation, complete chemistry models, instrument geometry, PDF/PPT rendering, media import, lesson persistence and recording) need to be implemented and tested incrementally.
