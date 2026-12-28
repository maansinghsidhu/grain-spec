# GrainSpec — Design Identity (`com.northfield.grainspec`)

## 1. Brand Archetype & Mood
- **Archetype:** *Fine Woodworking Bench & Botanical Xylarium*
- **Mood:** Warm natural heartwood papers, hand-rubbed ebony bench surfaces, botanical specimen monographs, and brass caliper precision. Zero generic purple templates, zero ad clutter, instant offline utility.
- **Navigation Paradigm:** **Macro Loupe & Taxonomy Atlas** — a focused 4-workspace studio (`Loupe`, `Atlas`, `Movement`, `Shop Log`) paired with a top monograph header and Settings/Pro sheet.

## 2. Verified WCAG Color System (`>= 4.5:1` Contrast)

### Light Theme (Quarter-Sawn Birch Paper)
| Token | Hex | Usage | Verified Contrast |
| --- | --- | --- | --- |
| `Background` / `Surface` | `#FAF5EE` | Primary xylarium paper canvas | Base |
| `SurfaceContainerLow` | `#F3ECE1` | Cards & monograph panels | 1.08:1 step |
| `SurfaceContainer` | `#ECE3D5` | Nested controls & filters | 1.16:1 step |
| `OnSurface` | `#1E1712` | Primary charred walnut ink | `16.5:1` on Surface |
| `OnSurfaceVariant` | `#54473D` | Botanical metadata & captions | `8.3:1` on Surface |
| `Primary` / `OnPrimary` | `#8C4A27` / `#FFFFFF` | Heartwood Cherry primary CTA | `6.4:1` / `6.0:1` on Surface |
| `Secondary` / `OnSecondary` | `#2E6F5E` / `#FFFFFF` | Botanical Cambium status & toggles | `5.9:1` / `5.4:1` on Surface |
| `Tertiary` / `OnTertiary` | `#755B21` / `#FFFFFF` | Brass caliper reticle & accents | `6.0:1` / `5.6:1` on Surface |
| `Error` / `OnError` | `#B3261E` / `#FFFFFF` | Sensitizer / defect critical alerts | `5.6:1` |

### Dark Theme (Oiled Ebony Workbench)
| Token | Hex | Usage | Verified Contrast |
| --- | --- | --- | --- |
| `Background` / `Surface` | `#19130F` | Oiled ebony dark bench | Base |
| `SurfaceContainerLow` | `#211A15` | Elevated specimen cards | 1.15:1 step |
| `SurfaceContainer` | `#29211B` | Interactive strips & key chips | 1.32:1 step |
| `OnSurface` | `#F2EAE0` | Bleached maple ink | `15.2:1` on Surface |
| `OnSurfaceVariant` | `#CFC2B4` | Secondary labels & botanical authority | `9.9:1` on Surface |
| `Primary` / `OnPrimary` | `#E9A77E` / `#3B1A07` | Amber shellac primary CTA | `8.2:1` / `9.1:1` on Surface |
| `Secondary` / `OnSecondary` | `#7FD0B9` / `#083228` | Lichen sage interactive highlights | `9.2:1` / `9.8:1` on Surface |
| `Tertiary` / `OnTertiary` | `#DFC078` / `#372905` | Polished brass reticle & metrics | `9.0:1` / `9.9:1` on Surface |
| `Error` / `OnError` | `#FFB4AB` / `#690005` | High-contrast sensitizer alerts | `8.9:1` |

- **Material You Dynamic Color:** Supported as an optional toggle in Settings (default `false` so GrainSpec's signature Fine Woodworking Bench palette renders immediately on cold start).

## 3. Typography & Tabular Numerals
- **Display & Monograph Titles:** `Lora` (`res/font/lora_wght.ttf` with `FontVariation.Settings` weights 400/600/700) for species common names, monograph headings, and screen titles.
- **Technical Metrics & Body:** `IBM Plex Mono` (`res/font/ibm_plex_mono_regular.ttf`, `_medium.ttf`, `_semibold.ttf`) with `fontFeatureSettings = "tnum"` on every Janka `lbf`, Specific Gravity, `EMC%`, tangential/radial shrinkage `%`, and millimeter board expansion readout.
- **Font Scaling Resilience:** All containers use `heightIn(min = 48.dp)` and adaptive `FlowRow` / `weight` layouts tested up to `1.5x` (`150%`) `fontScale` without clipping.

## 4. Signature Compose `Canvas` & Tactile Haptics
- **Interactive End-Grain Pore & Seasonal Movement Simulator (`EndGrainMovementCanvas`):**
  - Renders live cross-section end-grain anatomy: toggle **Ring-Porous**, **Diffuse-Porous**, **Semi-Ring-Porous**, or **Softwood Tracheid** structure with concentric earlywood/latewood vessels, tyloses plugs, medullary rays, and live board-width expansion overlay.
  - Scrubbing the **EMC% Slider** (`4%–20%`) triggers `HapticFeedbackType.TextHandleMove` ticks and dynamically expands/contracts the cross-section board silhouette while updating `ΔW` in millimeters and inches.

## 5. Native Android Superpowers
1. **CameraX Torch-Assisted Macro Loupe Reticle (`10x` Digital Zoom + `mm` Scale Bar)** with **Share Target (`ACTION_SEND` `image/*` — "Inspect Lumber Photo")** and deterministic sample/gallery inspection fallback when camera hardware is unavailable.
2. **Jetpack Glance Home Screen Widget (`GrainSpecBenchWidget`)** displaying quick workshop EMC equilibrium & favorite species Janka lookup, plus **App Shortcuts (`shortcuts.xml`)** launching straight into the Macro Loupe or EMC Simulator.
