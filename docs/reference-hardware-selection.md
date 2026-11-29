# WatchOS Reference Hardware Selection

**Recommended first target:** Wear OS emulator for continuous UI/CI testing, plus a Google Pixel Watch 3 (45 mm, Wi-Fi) as the physical integration device.
**Status:** Recommended app-development target; not a custom-firmware or replacement-OS target.

## Product boundary

The first WatchOS milestone is an Android/Wear OS-compatible companion experience: glanceable kOS information, notifications, media controls, device status, and phone-assisted kOS Connect workflows. It is not a promise to replace Google's or the watch manufacturer's operating system.

## Why this target

- Android's official Wear OS documentation supports physical-device debugging using ADB, including wireless debugging over the same Wi-Fi network.
- A physical watch is useful for testing sensors, GPU behavior, battery use, display behavior, and real phone/watch interaction.
- Pixel Watch is a relatively direct Wear OS reference for validating the app path without making Samsung One UI Watch-specific behavior the baseline.

Sources:
- [Create and run a Wear OS app](https://developer.android.com/training/wearables/get-started/creating)
- [Official Wear OS wireless debugging guide](https://developer.android.com/training/wearables/get-started/debug-wifi)
- [Google Pixel Watch factory-image terms and restrictions](https://developers.google.com/android/images-watch?hl=en)

## Development setup

1. Keep the Wear OS emulator as the required baseline for repeatable UI tests and CI.
2. Use a Pixel Watch 3 45 mm Wi-Fi as the initial physical test target; record the exact software/build version and region.
3. Enable Developer options, ADB debugging, and Wireless debugging on the watch.
4. Pair ADB over Wi-Fi using the pairing code shown by the watch. Keep the watch and development host on the same network; access-point isolation can block debugging.
5. Test installation, notifications, phone/watch pairing, offline behavior, reconnect, battery impact, and sensor permissions.
6. Maintain a second supported Wear OS emulator profile for screen-size and API-level coverage.

## Hard limitations

- Treat the Pixel Watch 3 as a **Wear OS application target only**. Do not plan to flash a custom kOS image onto it.
- Google's Pixel Watch factory-image terms restrict use to personal devices and prohibit modification, disassembly, reverse engineering, or redistribution except as allowed by the applicable license. Factory images are not a license to build or redistribute a replacement watch OS.
- Wireless ADB proves app debugging, not bootloader unlockability or kernel/firmware source availability.
- Do not claim full Wear OS replacement, unrestricted background execution, or sensor access until each is proven and platform-policy compliant.

## Qualification sequence

1. Make the Wear OS emulator app build and UI tests reproducible.
2. Install and debug the companion app on the physical Pixel Watch 3.
3. Validate phone pairing, local kOS Connect flows, notifications, permissions, offline/reconnect, and battery behavior.
4. Record API-level/device-specific gaps and publish a tested compatibility matrix.
5. Revisit custom firmware only if a different device has a documented, lawful unlock/flash/recovery path and the required source and firmware rights.

## Current status

No watch has been acquired or tested. The emulator plus Pixel Watch 3 is the recommended app-validation setup; no flashable WatchOS image is claimed.
