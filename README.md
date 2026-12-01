# kOS WatchOS

A native Wear OS companion for the kOS ecosystem.

## Target

- Wear OS emulator for development and automated checks
- Pixel Watch 3 (45 mm Wi-Fi) as the initial physical-device target
- Native Android/Wear OS app; this is **not custom watch firmware**

## First milestone

The foundation app establishes the kOS watch UI and build pipeline. Planned capabilities:

- kOS status dashboard and theme foundation
- Daily step counter with adjustable 8,000 / 10,000 / 12,000-step goals
- Daily hydration tracker with locally saved progress
- One-minute guided breathing coach
- Flashlight, quick timer, and stopwatch
- Phone pairing and connection status
- Paired-phone notifications, actions, and quick replies
- Media controls
- Watch and phone battery/device status
- Offline utilities and find-device action
- Local/device-to-device sync, with optional kOS Cloud sync
- Custom watch faces and complications

The watch handles glanceable interactions. Account management and heavier sync tasks belong on the paired phone.

## Build

The GitHub Actions workflow builds the debug APK and runs unit tests. Download the `kOS-WatchOS-debug` artifact from the Actions run to install it on a Wear OS emulator or compatible watch.

## Design

Preserve the kOS visual identity. Initial UI uses a clean, dark watch-first layout; shared themes will include Dark, Light, Lamplight, and Liquid Glass as the design system matures.
