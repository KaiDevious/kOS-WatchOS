# Reference Watch Selection Criteria

**Status:** No hardware/platform target selected. The first milestone is a reproducible development target, not a complete replacement for a proprietary wearable platform.

## Required gates

A candidate watch must have:
- A documented developer unlock or flash process that does not require bypassing access controls.
- Publicly available hardware specifications and sufficient kernel/firmware documentation for the intended stack.
- A recoverable bootloader or documented unbrick procedure.
- Display, touch/button input, Bluetooth, charging, and battery telemetry support.
- A workable development/debug path and reproducible image flashing.
- A power budget that supports the intended background and companion behavior.

## Qualification sequence

1. Decide whether the first deliverable is a native companion application, a watch firmware prototype, or a full operating-system image.
2. Record exact model, SoC, memory, display, radios, bootloader, firmware, and source availability.
3. Build and flash a minimal hello-world/watch-face image using the documented path.
4. Measure idle, display-on, Bluetooth-connected, and notification power consumption.
5. Prove a local companion link and safe recovery before adding sync features.

Do not claim support for a complete Wear OS replacement until the proprietary service/API dependencies and licensing constraints are resolved.
