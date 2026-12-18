# v1.3.0 — Changelog

## New Features
- **Armor Toughness Bar & Number** — displays `Attributes.ARMOR_TOUGHNESS` above armor icons with smooth animation and scaled number.
- **Independent Toughness Toggles** — toggle the toughness bar and toughness number independently in config and HUD Editor (`Home` key).
- **HUD Editor Toughness Preview** — preview bar and number are shown directly inside the HUD Editor (defaults to `8` if current toughness is `0`).

## Improvements
- **Removed LDLib2 dependency** — all bars and icons now render purely with vanilla `GuiGraphics`.
- **Refined bar visuals** — soft outer contour, crisp dark border, glossy top highlight, and subtle bottom edge.
- **Compact bar typography** — scaled numbers (`0.75f`) centered cleanly above each bar with shadow.
- **Default bar height** — tightened from `6` to `5` pixels.
- **Hardcode cleanup** — centralized `MODID`, default bar dimensions/ranges, default HUD anchors, and localized HUD Editor labels (`EN` / `RU`).
- **Fixed `ArmorPosition` preservation** — saving in HUD Editor no longer forces `CUSTOM` unless armor icons were actually moved.
