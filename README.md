<div align="center">

# Java AFK NaNo  
**Lightweight Android Minecraft Java AFK Bot**

[![Version](https://img.shields.io/badge/Version-4.1-emerald.svg)]()
[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)]()
[![Language](https://img.shields.io/badge/Language-Kotlin-purple.svg)]()
[![Size](https://img.shields.io/badge/Size-~2.8MB-blue.svg)]()
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](./LICENSE)

</div>

## Overview

Java AFK NaNo is the lightweight edition of Java AFK. It is built for users who want a simple, low-usage AFK bot without the heavier embedded Node.js runtime. Credits to kakashi lite for making the engine :)

## Core Capabilities

- **Pure Kotlin protocol engine** — supports Minecraft Java 1.8 through 26.1 (46 protocols) with zero Node.js overhead
- **Zero-idle resource footprint** — lazy engine startup and zero background timers when no bots are running
- **Low RAM & data usage** — protocol-level chat filtering, configurable view distance, and compact buffers
- **Multi-account Microsoft auth** — encrypted with Android Keystore AES-GCM, with live Minecraft skin head avatars
- **Multi-bot friendly** — run multiple servers concurrently with configurable concurrency caps, Wi-Fi-only guardrail, and low-battery auto-stop
- **Automation & Safety** — startup command sequences, chat auto-triggers, anti-AFK movement (Jump / Look / Mix), auto-respawn, auto-stop timer, low-HP disconnect, phone alerts, and optional Discord webhooks
- **Material 3 Expressive UI** — emerald Light / Dark / AMOLED + Material You themes, smooth transitions, unified tabbed settings sheets, and 1-tap log/chat copy

## Comparison

| | Java AFK | Java AFK NaNo |
| :--- | :--- | :--- |
| **Engine** | Embedded Node.js + Mineflayer | Pure Kotlin |
| **Bot Limit** | 5 bots | No fixed limit |
| **RAM Usage** | Higher | Lower |
| **Data Usage** | Higher | Lower |
| **Best For** | Full-featured AFK sessions | Lightweight long-running AFK |

## Feature Availability

| Feature | Java AFK | Java AFK NaNo |
| :--- | :---: | :---: |
| **In-game menu / window handling** | ✅ | ❌ |
| **Low data usage** | ❌ | ✅ |
| **Low RAM usage** | ❌ | ✅ |
| **No fixed bot limit** | ❌ | ✅ |

> Java AFK provides more advanced bot visibility, including menu/window handling.  
> Java AFK NaNo focuses on staying lightweight, stable, and efficient.

## Preview

<p align="center">
  <img src="./Screenshots/server-list-add.png" alt="Server Management" width="48%" />
  <img src="./Screenshots/session-log.png" alt="Live Session Logs" width="48%" />
</p>

## Quick Start

1. Install the latest APK from the [Releases](../../releases) page.
2. Add your server with the **+** button.
3. Tap the play toggle to start.
4. Sign in with Microsoft if required (or manage accounts from the top bar).
5. The bot connects and stays online with minimal resource usage.

## Security & Privacy

- **Official Microsoft OAuth 2.0 device-code login:** Sign-in goes straight from your device to Microsoft (`login.live.com` -> Xbox Live -> XSTS -> Minecraft Services). Java AFK NaNo never sees or handles your Microsoft password.
- **Why Microsoft's login page mentions Xbox / Nintendo Switch:** The app uses the standard public Minecraft OAuth client ID (`00000000441cc96b` in `android/engine/src/main/kotlin/dev/mstheesha/afk/engine/Auth.kt`), which Microsoft labels under Xbox / Nintendo Switch.
- **Encrypted local token storage:** Refresh and access tokens are encrypted with a non-exportable 256-bit AES-GCM key inside Android Keystore (`KeystoreTokenStore.kt`) and stored in `MODE_PRIVATE` SharedPreferences. `android:allowBackup="false"` blocks ADB and cloud backups from extracting tokens.
- **Zero third-party servers or telemetry:** No analytics, no token logging, and no backend proxy. Network traffic only goes to official Microsoft/Minecraft auth endpoints, the Minecraft servers you add, Minecraft skin avatars, and optional official Discord webhook URLs (`https://discord.com/api/webhooks/...`).
- **Verifiable releases:** Check the `.sha256` checksum file attached to each GitHub Release to verify your downloaded APK before installing.

## License

Java AFK NaNo is open-source software licensed under the [GNU General Public License v3.0 (GPL-3.0)](./LICENSE).
