# kOS-WatchOS

The wearable experience in the kOS Everywhere ecosystem.

## Product direction

kOS-WatchOS is a lightweight wearable product focused on glanceable information and companion functions, not a miniature phone. Initial features may include watch faces, notifications, media controls, device status, offline utilities, and phone-assisted kOS Connect workflows.

## Platform approach

The initial development path is a Wear OS companion application, tested in the Wear OS emulator and on a proposed Pixel Watch 3 (45 mm, Wi-Fi) physical target. This does not imply a custom firmware path; proprietary Google components are not assumed replaceable or redistributable. Do not claim a complete Wear OS replacement until platform licensing and technical requirements are proven.

## Initial scope

- Select a supported wearable development target.
- Build a minimal watch interface and watch-face prototype.
- Define phone companion and pairing responsibilities.
- Support compact, accessible versions of the four kOS themes.
- Establish battery, background execution, notification, and offline constraints.

## Current status

**Pre-alpha / app-validation phase.** The emulator plus Pixel Watch 3 is the proposed test setup and has not been acquired or qualified. No flashable watch image or production wearable OS is claimed.

## Shared foundations

- [kOS-Core](https://github.com/KaiDevious/kOS-Core)
- [kOS-Connect](https://github.com/KaiDevious/kOS-Connect)
- [kOS-Design](https://github.com/KaiDevious/kOS-Design)
- [kOS-PhoneOS](https://github.com/KaiDevious/kOS-PhoneOS)

## License

Apache-2.0 for original repository code. Upstream platform components and dependencies retain their own licenses.
