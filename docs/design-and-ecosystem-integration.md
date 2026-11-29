# Shared kOS Design and Ecosystem Integration

## Official appearance contract

Use the shared token registry in kOS-Design. The official theme set is exactly Dark, Light, Lamplight, and Liquid Glass. Preserve the canonical names and map semantic tokens to watch-native surfaces, typography, complications, and controls.

Supported accent families are amber, slate, blue, green, purple, and red. Do not communicate status through color alone.

Liquid Glass is progressive enhancement, not a requirement. Prefer opaque, low-power surfaces when transparency or blur harms readability, battery life, or performance. Respect platform reduced-transparency settings.

## Ecosystem integration

- Implement only the kOS-Core data categories that make sense on a small wearable.
- Use kOS-Connect pairing and revocation contracts; the phone may act as a relay when platform background limits require it.
- Keep essential watch functions available offline.
- Sync notification preferences rather than replaying historical notifications.
- Do not transfer sensitive notification content by default.
- Cloud backup is optional and must not be required for local companion behavior.

## Acceptance checks

- All four official themes remain legible on the target display.
- AOD and low-power states use bounded refresh and avoid unnecessary blur.
- Essential actions work with the target's available input methods.
- Pairing and revocation remain visible and understandable on the watch/companion UI.
- Sync behavior is bounded by battery, radio, and background execution budgets.
