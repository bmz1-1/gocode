# GoCode

GoCode is a free Android coding-learning app built with Kotlin and Jetpack Compose.

## Implemented in the current prototype
- Dark Material 3 interface with Home, Learn, Code, Awards and Profile tabs.
- First interactive Python lesson and multiple-choice check.
- Ten-life learning mechanic with a surprise free refill prompt at zero lives.
- Last-heart warning when one life remains.
- Beginner assistance toggle in the editor preview.
- Local persistence for lives, first lesson completion, XP and beginner-assistance preference.
- 25 XP for completing the first lesson and a simple level calculation.

## Planned next
- Multiple lessons and complete beginner courses for Python, C, C++, C#, Lua, JavaScript and HTML/CSS.
- Working multi-language editor and safe code execution.
- Spell checker, debugger, AI tutor, project workshop and offline lessons.
- Skill tree, challenge tower, revision system, achievements, streaks and daily goals.

## Build
Open this repository in Android Studio with JDK 17 and Android SDK 35 installed, then sync Gradle and run the app configuration.

This is an early prototype, not a finished release. The editor currently previews text; it does not execute code yet. Progress is currently stored locally on the device. All planned features are intended to remain free, with no ads or subscriptions.

## Automated APK builds
Every push to `main` and every pull request targeting `main` runs the Android debug APK workflow. The generated `GoCode-debug-apk` can be downloaded from the successful run's Artifacts section. The workflow can also be started manually from the Actions tab.
