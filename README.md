# FlowLock — Good Lock-Style Suite for ColorOS 17

**FlowLock** is a native Kotlin & Jetpack Compose customization hub inspired by Samsung Good Lock, designed for OPPO, OnePlus, and Realme devices running **ColorOS 17** (and compatible Android 14–17 builds) — **no root required**.

## Download APK (Direct)

- **[Download FlowLock-v1.0.0-debug.apk](https://github.com/nimishpilani43-droid/FlowLock/releases/download/v1.0.0/FlowLock-v1.0.0-debug.apk)** (~15.9 MB)
- [View v1.0.0 Release Notes](https://github.com/nimishpilani43-droid/FlowLock/releases/tag/v1.0.0)

## Modules

| Module | Good Lock Equivalent | Highlights |
| --- | --- | --- |
| **QuickStar** | QuickStar | Live status bar preview, clock seconds, battery %, hide VPN/Alarm/NFC/BT/Rotate/Cast/Headset/VoLTE/Wi-Fi/Mobile icons (`icon_blacklist`). |
| **LockStar** | LockStar | Always-On Display, raise-to-wake, lock notifications & sensitive content redaction, instant power lock, grace timeout, ColorOS full auth unlock. |
| **FlowUp** | Home Up | Window / Transition / Animator duration scales with 1-tap Living Flow presets (`Off`, `0.25x`, `0.5x`, `1.0x`), display DPI (`wm density`), font scale, long-press delay, pointer speed. |
| **DisplayLab** | Display Assistant | Peak & minimum refresh rate lock, OPlus refresh policy mode, OSIE video boost, sharpness enhancer, screen timeout, adaptive brightness, Night Display, high-contrast text. |
| **SoundAssist** | SoundAssistant | Safe volume bypass, system haptics, charging chime, lock/touch sounds, dial tones, mono audio, stereo L/R balance, USB audio auto-routing. |
| **MultiStar** | MultiStar & Routines | Force resizable activities, freeform floating windows, external desktop mode, stay awake while charging, Private DNS (AdGuard/1.1.1.1/Quad9), OPlus game FPS boost flag, adaptive battery & ad-tracking opt-out. |

Plus:
- **Profiles & Backup**: One-tap routines (*Living Flow Snappy*, *120Hz Butter Lock*, *Minimal Status Bar*, *Ultra Endurance*, *Gaming Pro*, *Stock Balanced*), custom snapshots, JSON export/import, ADB batch script generator, and automatic **Restore Original Backup**.
- **Hidden Lab**: Safe intent launcher for Notification History, Wireless Debugging, Developer Options, Radio/5G Info, Testing Menu, Battery Optimization, Demo Mode, and more.
- **Settings Editor**: Built-in SetEdit-style browser/editor for `system`, `secure`, and `global` tables.
- **Quick Settings Tiles**: *Flow Speed* (0.5x ↔ 1.0x) and *Peak Hz* (120Hz Lock ↔ Adaptive) tiles for the ColorOS 17 Control Center.

## Access Tiers (No Root Required)

1. **Standard (`WRITE_SETTINGS`)**: Enable "Modify system settings" for FlowLock from **Access Hub**. Unlocks `System` table tweaks immediately.
2. **ADB Secure (`WRITE_SECURE_SETTINGS`)**: Run once from a PC or wireless ADB (persists across reboots):
   ```bash
   adb shell pm grant com.flowlock.coloros android.permission.WRITE_SECURE_SETTINGS
   ```
3. **Shizuku (UID 2000)**: Uses the official Shizuku API 13 `UserService` (`IShellService.aidl`) for shell-level tweaks such as `wm density` DPI scaling.

### ColorOS 17 / OPlus Notes
- In **Developer options**, enable **Disable permission monitoring** (or turn OFF **Permission monitoring**) so ColorOS allows Shizuku Binder IPC and ADB permission grants.
- Enable **Disable adb authorization timeout** to keep Wireless Debugging paired.
- Whitelist FlowLock and Shizuku in Battery Optimization so ColorOS doesn't kill Quick Settings tile updates.

## Build

```bash
cd FlowLock
gradle assembleDebug
```

The debug APK outputs to `app/build/outputs/apk/debug/app-debug.apk`.
