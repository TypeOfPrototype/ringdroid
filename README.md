# Ringdroid NG (Next Generation)

This branch represents the effort to port the classic **Ringdroid** application to a modern Android UI and backend, ensuring compatibility and a fresh experience on newer Android devices.

## 🚀 Project Mission

We are replicating the beloved functionality of the original Ringdroid using updated languages, tools, and a modernized UI design. The goal is to bring the classic ringtone editor to the current Android ecosystem while preserving its core utility.

## 🚧 Status: Work in Progress

This project is currently under active development.
*   **Legacy Code:** The original Java codebase resides in `com.ringdroid`.
*   **New Code:** The modern Kotlin codebase is being built in `com.ringdroidNG`.

Please note that the app is in a transition phase, and you may encounter a mix of old and new components as we migrate features.

## 🛠️ Tech Stack

We are leveraging a modern Android technology stack to build a robust and maintainable application:

*   **Language:** [Kotlin](https://kotlinlang.org/) (100% for new code)
*   **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
*   **Dependency Injection:** [Hilt](https://dagger.dev/hilt/)
*   **Concurrency:** [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & Flow
*   **Architecture:** MVVM (Model-View-ViewModel) with Clean Architecture principles

## 🏗️ Building the Project

To build the project, you can use the standard Gradle wrapper:

```bash
./gradlew build
```

The APK will be generated in `app/build/outputs/apk/debug/`.

## 🤝 Contribution

This is currently a focused internal effort to modernize the codebase.
