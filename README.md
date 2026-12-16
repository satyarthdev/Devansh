# DEVANSH

A native Android esports tournament app prototype for the DEVANSH community.

## Design
- Warm cream, terracotta and muted-gold palette (no blue/black theme)
- Home, Matches, Results and Teams sections
- Free Fire tournament landing area
- Username + Player UID + private PIN/password login UI (no OTP)
- Small footer credit: SatyarthDev

## Build an APK
GitHub Actions builds a debug APK on every push to `main`.
Open **Actions → Android APK → latest successful run → Artifacts → devansh-debug-apk**.

## Current MVP status
This repository contains the Android UI prototype. Match feeds, registration, team data, real login, and admin operations are not connected to a backend yet. No fake match results are displayed.

## Security
- The login form is currently a visual prototype and does not authenticate users.
- A real admin panel must be protected by server-side role checks and a private admin account. Hiding an admin button in the app is not security.
- Do not put admin passwords, signing keys, API secrets, or private credentials in source code.
- Before public launch, connect a backend with secure password hashing, session handling, authorization, rate limiting, and audit logs.

## Tech
Kotlin, Jetpack Compose, Material 3, Android Gradle Plugin.
