[中文](README.md) | [English](README.en.md)

# Sheep Adwaita Theme (GTK4 Style)

[![CI](https://github.com/sheep-loader/sheep-adwaita/actions/workflows/ci.yml/badge.svg)](https://github.com/sheep-loader/sheep-adwaita/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/sheep-loader/sheep-adwaita)](https://github.com/sheep-loader/sheep-adwaita/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0--or--later%20%7C%20Sheep%20Authorized-blue)](LICENSE)

- **Mod ID**: `sheep.theme.adwaita`
- **Project directory / artifact name**: `sheep-adwaita`
- **Version**: `1.0.0`
- **Platforms**: PC + Android (`environment: "*"`, `schemaVersion: 3`)
- **Entrypoint**: `sheep.adwaita.SheepAdwaitaMod` (implements `sheep.loader.api.ModInitializer`)
- **Dependencies**: `sheeploader >=0.9.0, <2.0.0`, `sheep.api >=0.9.0, <2.0.0`
- **Log prefix**: `[sheep-adwaita]`

A GTK4 / libadwaita-inspired UI theme and reusable component library built on the shared `sheep-api` Scene2D UI system, including an independently toggleable theme demo / settings page. **It does not replace the native main menu or modify game files**; by default it only registers entry points, and the demo opens only after the user clicks it.

> This implementation only references the Adwaita visual language (light/dark tokens, rounded corners, thin borders, focus rings, spacing, and typography hierarchy). It **does not contain** GTK/libadwaita source code, icons, fonts, or screenshot assets; it also ships no game resources, APKs, or font files.

- Contributing: [CONTRIBUTING.en.md](CONTRIBUTING.en.md) · Security: [SECURITY.en.md](SECURITY.en.md) · Support: [SUPPORT.en.md](SUPPORT.en.md) · Code of Conduct: [CODE_OF_CONDUCT.en.md](CODE_OF_CONDUCT.en.md)
- Changelog: there is currently no separate `docs/CHANGELOG.md`; version changes are tracked in this README and on the Releases page.

---

## 1. Feature Overview

### Theme system
- `ThemeTokens`: complete colors (base colors plus derived state colors), corner radii (12px for windows/cards, 8px for buttons/inputs), 1px borders, 2px focus rings, 4/8/12/16/24 spacing, typography scale (30 / 23 / 20 / 19 / 18 / 15 / 14), shadows, and touch-target parameters.
- Light and dark themes, defaulting to light; the **Light / Dark** toggle in the top-right corner applies immediately and persists to config.
- Complete Chinese and English copy; the language button in the top-right corner switches immediately and persists to config.
- Config persistence: `sheep-mod/.sheep/config/sheep.theme.adwaita/config.json`
  ```json
  {
    "theme": "light",
    "language": "zh"
  }
  ```
  - `theme`: `"light"` / `"dark"`
  - `language`: `"zh"` / `"en"`
  - Invalid values automatically fall back to light / Chinese and are normalized and written back; settings survive restarts.
- `AdwaitaDrawables`: fully procedural generation (Pixmap / Texture / NinePatchDrawable / TextureRegionDrawable), including rounded rectangles, borders, focus rings, dividers, soft shadows, switch tracks and knobs, checkboxes and checkmarks, dropdown arrows, plus/check/status-dot icons.
  - No external image assets are used.
  - Textures are cached per theme mode and reused; `AdwaitaTheme.get().disposeResources()` releases all textures on `GameShutdownEvent`.

### Fonts and Chinese display
- `SheepApi.ui().theme().useDefaultCjkFont(24)` is called during `onLoad` and on `GameReadyEvent`, ensuring the game's bundled CJK font (Noto Sans CJK / DOSGothic fallback) is configured before the shared Skin is built for the first time.
- A 19px copy of the game's bundled CJK font is loaded and cached through `FontManager.loadDefaultCjkFont(19)` for text fields, select boxes, and body text; the font cache is released by `sheep-api`'s `FontManager.disposeAll()` on shutdown; if unavailable, it falls back to the shared Skin font.
- Titles and section headings reuse the shared Skin's `title-font` and scale through `Label#setFontScale`; no font files are bundled.

### Base widgets (`sheep.adwaita.ui`)
All widgets wrap the shared Scene2D / `Skin` without modifying the official `UiKit` / `Skin` styles:

| Widget | Class / factory method | State coverage |
|---|---|---|
| Buttons (primary/secondary/danger/flat/icon-text/segmented/nav) | `AdwaitaButton`, `AdwaitaUi.primaryButton/secondaryButton/dangerButton/flatButton/iconTextButton/toggleChip/navButton` | normal / hover / pressed / disabled / focused / selected(checked) |
| Text fields | `AdwaitaTextField`, `AdwaitaUi.textField/errorField/disabledTextField` | normal / focused / error / disabled |
| Checkboxes | `AdwaitaCheckBox`, `AdwaitaUi.checkBox` | unchecked / checked / hover / disabled / focused |
| Switches | `AdwaitaSwitch`, `AdwaitaUi.switchControl/switchRow` | off / on / hover / pressed / disabled / focused |
| Sliders | `AdwaitaSlider`, `AdwaitaUi.slider` | normal / hover / pressed / disabled / focused (2px focus ring) + keyboard left/right |
| Progress bars | `AdwaitaUi.progressBar` | normal / disabled |
| Select boxes | `AdwaitaSelectBox`, `AdwaitaUi.selectBox` | normal / hover / open(focus) / disabled |
| Cards / panels | `AdwaitaCard`, `AdwaitaUi.card/panel/windowCard` | 12px radius + 1px border + procedural shadow |
| Header bars / sidebars | `AdwaitaHeaderBar`, `AdwaitaUi.headerBar/sidebarBackground/contentBackground` | top/bottom rounded corners, layered backgrounds |
| List rows | `AdwaitaListRow`, `AdwaitaUi.listRow` | normal / hover / pressed / selected / disabled / focused |
| Banners / dividers / badges | `AdwaitaUi.banner/divider/badge` | info / success / warning / error |
| Modal dialogs / confirm / input | `AdwaitaDialogs`, `AdwaitaUi.showInfoDialog/showConfirmDialog/showInputDialog` | `UiLayer.MODAL` + backdrop + keyboard focus cleanup |
| Toast | `AdwaitaToast`, `AdwaitaUi.toast` | `UiLayer.TOOLTIP`, bottom-center, auto-dismiss after 2.6s via `SheepApi.scheduler()` |
| Scroll areas | `AdwaitaUi.scrollPane` | thin rounded scrollbar, touch drag/wheel, vertical only |

### Interaction and performance
- All UI updates, rebuilds, and Toast timers run on the main thread; rebuilds/closures are coalesced to the next frame through `SheepApi.scheduler().runLater(0, ...)` to avoid removing actors during click-event iteration; repeated clicks do not queue duplicates.
- The demo has no per-frame `update` logic and allocates no per-frame objects; hover/pressed states use Scene2D style changes, and slider text updates only on `ChangeEvent`.
- Touch targets: buttons, fields, nav items, and switch rows are at least 48 logical pixels; list rows are 56–60 logical pixels. The logical viewport is fixed at 1920x1080 (`FitViewport`); mobile scales proportionally with margins, no overflow or overlap, and long text scrolls and wraps automatically.
- Focus ring: clicking a button, switch, checkbox, or slider gives it keyboard focus and shows a 2px `accent` focus ring; dialogs focus the primary button or input field on open and clear the Stage keyboard focus on close.

---

## 2. Demo and Entry Points

### How to open
1. **Mod Settings**: main menu lower-left Sheep toolbar -> **Mod Settings** -> **Sheep Adwaita Theme**.
2. **Standalone Demo window**: main menu lower-left Sheep toolbar -> **Sheep Adwaita** button (`Ui.menuButtons().add(...)`), opening as a `UiLayer.MODAL` overlay; use the top-right **Close** button or close the settings page to return to the native UI.

The first load never opens any UI automatically and never replaces `MAIN_MENU`.

### Demo pages (left navigation + right scrollable content)
1. **Overview**: 12 color swatches with hex values, 4/8/12/16/24 spacing rhythm samples, 30/23/19/15 typography samples, and Chinese/English text examples.
2. **Buttons**: primary/secondary/danger/flat/icon-text buttons; normal/disabled/selected/unselected toggle chips; one button is focused automatically when the page opens to demonstrate the focused ring.
3. **Inputs**: normal, filled, error (red border + error text), and disabled text fields; checkboxes (checked/unchecked/disabled); switch rows (on/off/disabled, clicking the label also toggles); slider with live percentage; progress bar; select box (enabled/disabled).
4. **Lists / Cards**: two-column nested cards; list rows with title/subtitle/trailing metadata/selected/disabled states.
5. **Dialogs / Toast**: info dialog, confirm dialog, danger confirm dialog, input dialog; four Toast kinds (info/success/warning/error); four inline banner kinds.
6. **About**: version, modId, author, current theme/language, Loader/API versions, config file path, font notes, license and reuse notes.

> The delivery environment did not launch the game client, so no in-game screenshots are attached; the demo page description above corresponds to the actual page structure and all strings in `DemoStrings.java` / `DemoPage.java`.

---

## 3. PC Build and Loading

Requirements: JDK 17+ (compiling to Java 8 bytecode, major version 52), bundled Maven Wrapper (`./mvnw`; system `mvn` also works).
Compile-time dependencies are `sheep-loader` / `sheep-api` (`provided`; default version `0.9.7`, override with `-Dsheep.version=<version>`). If those artifacts are not in the local `~/.m2` repository, install them once from the sibling `sheep-loader` checkout:

```bash
cd ~/sheep-loader
./mvnw -pl sheep-core,sheep-loader,sheep-api -am install -DskipTests
```

Then build in this project:

```bash
cd ~/sheep-adwaita
./mvnw test          # unit tests (25 tests)
./mvnw package       # produces target/sheep-adwaita-1.0.0.jar
# or use the script:
bash scripts/build-pc.sh
```

PC artifact: `~/sheep-adwaita/target/sheep-adwaita-1.0.0.jar` (also copied to `~/sheep-adwaita/dist/` with a `.sha256` file).

Installation:
1. Copy `sheep-adwaita-1.0.0.jar` (or the copy in `dist/`) into the game's `sheep-mod/` directory;
2. Confirm `sheep-mod/sheep-api.jar` exists (the installer places it automatically);
3. Launch the game through sheep-loader (original game files are never modified);
4. The log should contain `[sheep-adwaita]` entries for loading, config reading, and entry registration;
5. Open **Mod Settings** or **Sheep Adwaita** from the main menu's Sheep toolbar.

---

## 4. Android pack-mod Build

Android code mods must be **DEX JARs** (`mod.json` + `classes.dex`; `.class` entries alone are invalid). Convert with `sheep-mobile-patcher.jar`'s `pack-mod` (this repository environment used the 0.9.7 patcher):

```bash
cd ~/sheep-adwaita
PATCHER=../sheep-loader-android/release/sheep-loader-0.9.7/sheep-mobile-patcher.jar
java -Djava.awt.headless=true -Xmx1g -jar "$PATCHER" pack-mod \
  target/sheep-adwaita-1.0.0.jar \
  -o target/sheep-adwaita-1.0.0-android.jar

# or use the script (locates the patcher automatically, builds the PC JAR first, and validates output):
bash scripts/build-android.sh
```

The script also accepts the patcher path as its first argument or via `SHEEP_MOBILE_PATCHER`.

Android artifact: `~/sheep-adwaita/target/sheep-adwaita-1.0.0-android.jar` (also copied to `~/sheep-adwaita/dist/` with a `.sha256` file).

Verify the DEX JAR (must contain `classes.dex` and no `.class`):
```bash
unzip -l ~/sheep-adwaita/target/sheep-adwaita-1.0.0-android.jar
# expect mod.json, classes.dex, META-INF/... and zero .class entries
```

Install on a phone:
1. Copy the DEX JAR to the public mod directory `/storage/emulated/0/sheep-mod/` (for example `sheep-adwaita-1.0.0-android.jar`);
2. Launch the game through the 0.9.7 mobile runtime, then open **Mod Settings** / **Sheep Adwaita** from the main menu Sheep toolbar.

Dual-platform constraint checklist:
- Uses only the shared Scene2D / `sheep.api.ui` API; no Mixin, ASM, Nashorn, nested JARs, `NativeUi.addButton`, AWT/Swing, or PC-only reflection;
- `mod.json` uses `schemaVersion: 3`, `environment: "*"`, and `entrypoints.main`; dependency ranges are compatible with 0.9.0+ / 1.x;
- Java 8 bytecode baseline;
- No bundled font files; Chinese text uses the game's bundled CJK font.

> Note: this environment completed DEX conversion and static checks (83 classes packed into one `classes.dex`, no `.class` entries, no forbidden references), but **did not launch the game on a real Android device or emulator**; it also did not launch the PC game client in this environment for real in-game verification. Therefore "runs on real Android devices" and "PC in-game visual result" remain unverified and should be checked on the target platform following the steps above. API references were checked against the 0.9.7 Android `sheep-api.jar`.

---

## 5. Configuration

Config file: `sheep-mod/.sheep/config/sheep.theme.adwaita/config.json` (obtained via `SheepApi.config("sheep.theme.adwaita", "config.json")`).

```json
{
  "theme": "light",
  "language": "zh"
}
```

- Defaults (light + Chinese) are written on first load; if `save()` fails, a `[sheep-adwaita]` warning is logged and the in-memory values continue to be used.
- Theme/language changes persist immediately and survive restarts; invalid `theme`/`language` values fall back and are normalized and written back.
- The About page displays the actual config file path.

---

## 6. Reuse in Other Mods

Public entry points:
- `sheep.adwaita.AdwaitaTheme`
  - `AdwaitaTheme.get().tokens()` returns the current `ThemeTokens`
  - `AdwaitaTheme.get().setMode(ThemeMode.LIGHT/DARK)`, `toggleLanguage()`
  - `AdwaitaTheme.get().subscribe(Listener)` subscribes to theme/language changes
  - `AdwaitaDrawables` is cached and disposed by the theme
- `sheep.adwaita.ui.AdwaitaUi`
  - Constructor: `new AdwaitaUi(UiContext ctx)` (must be called on the main thread after the first UI frame)
  - Widget factories: `primaryButton`, `secondaryButton`, `dangerButton`, `flatButton`, `iconTextButton`, `toggleChip`, `navButton`, `textField`, `errorField`, `checkbox`, `switchRow`, `slider`, `progressBar`, `selectBox`, `card`, `panel`, `windowCard`, `headerBar`, `banner`, `divider`, `badge`, `listRow`, `scrollPane`
  - Dialogs and Toast: `showInfoDialog`, `showConfirmDialog`, `showInputDialog`, `toast`
- Other reusable classes: `ThemeTokens`, `ThemeMode`, `ColorMath`, `LayoutSpec`, `ThemePreferences`, `AdwaitaFonts`, `AdwaitaDrawables`, `AdwaitaButton`, `AdwaitaTextField`, `AdwaitaCheckBox`, `AdwaitaSwitch`, `AdwaitaSlider`, `AdwaitaSelectBox`, `AdwaitaCard`, `AdwaitaHeaderBar`, `AdwaitaListRow`.

Example (inside a custom `UiOverlay.createActor(UiContext ctx)` or `SettingsPage.createActor(UiContext ctx)`):
```java
AdwaitaUi ui = new AdwaitaUi(ctx);
AdwaitaCard card = ui.card();
card.add(ui.cardTitle("Hello Adwaita")).growX().left().padBottom(12).row();
Table controls = new Table();
controls.add(ui.primaryButton("OK", () -> ui.toast("Saved"))).height(48).minWidth(120);
card.add(controls).row();
return card;
```

Cross-mod class loading notes:
- On PC, all mods share the same system class loader, so other mods can reference these public classes directly (as a dependency or bundled copy).
- On Android, each DEX mod uses its own `InMemoryDexClassLoader`, so **cross-mod class loading is not guaranteed**. To reuse this in another Android mod, copy the source (at least `sheep/adwaita/theme/*` and `sheep/adwaita/ui/*`, keeping `AdwaitaLog` or replacing its logger) into that mod, or use it as a reference; do not bundle duplicate classes in multiple mods (PC would trigger duplicate-class validation).

### Resource lifecycle
- Procedural textures are cached per theme mode (light/dark) and reused across page reopens; closing a page removes actors and listeners without regenerating textures.
- `AdwaitaTheme.get().disposeResources()` releases all `Texture` objects on `GameShutdownEvent`.
- Fonts are cached by the shared `FontManager` and released when the UI closes; this mod holds no external font or image streams.

---

## 7. Source Structure

```text
~/sheep-adwaita/
├─ pom.xml
├─ mvnw / mvnw.cmd / .mvn/
├─ README.md / README.en.md
├─ LICENSE / LICENSE-CLOSED-SOURCE.md
├─ CONTRIBUTING.md / CONTRIBUTING.en.md
├─ CODE_OF_CONDUCT.md / CODE_OF_CONDUCT.en.md
├─ SECURITY.md / SECURITY.en.md
├─ SUPPORT.md / SUPPORT.en.md
├─ scripts/
│  ├─ build-pc.sh
│  ├─ build-android.sh
│  └─ verify-repo.py
├─ src/main/resources/mod.json
├─ src/main/java/sheep/adwaita/
│  ├─ SheepAdwaitaMod.java          # ModInitializer: settings page, menu button, demo window, lifecycle
│  ├─ AdwaitaTheme.java             # public theme entry: mode/language/config/listeners/texture cache/font setup
│  ├─ AdwaitaLog.java               # [sheep-adwaita] logger
│  ├─ theme/
│  │  ├─ ThemeMode.java
│  │  ├─ ThemeTokens.java           # light/dark design tokens (pure Java)
│  │  ├─ ColorMath.java             # ARGB/blending/contrast/hex (pure Java)
│  │  ├─ ThemePreferences.java      # config.json read/write (pure Java + ModConfig)
│  │  ├─ LayoutSpec.java            # 1920x1080 / mobile FitViewport layout calculations
│  ├─ ui/
│  │  ├─ AdwaitaDrawables.java      # Pixmap/Texture/NinePatch procedural drawing and cache disposal
│  │  ├─ AdwaitaFonts.java          # game CJK font + font-size scaling
│  │  ├─ AdwaitaUi.java             # public widget factory
│  │  ├─ AdwaitaButton.java / AdwaitaTextField.java / AdwaitaCheckBox.java
│  │  ├─ AdwaitaSwitch.java / AdwaitaSlider.java / AdwaitaSelectBox.java
│  │  ├─ AdwaitaCard.java / AdwaitaHeaderBar.java / AdwaitaListRow.java
│  │  ├─ AdwaitaDialogs.java / AdwaitaToast.java
│  │  └─ FocusSupport.java
│  └─ demo/
│     ├─ DemoStrings.java           # Chinese/English copy (185 keys)
│     └─ DemoPage.java              # six-page left navigation + theme/language switch + rebuild scheduling
└─ src/test/java/sheep/adwaita/
   ├─ ModManifestTest.java
   ├─ theme/ColorMathTest.java
   ├─ theme/ThemeTokensTest.java
   ├─ theme/ThemePreferencesTest.java
   ├─ theme/LayoutSpecTest.java
   └─ demo/DemoStringsTest.java
```

---

## 8. Tests and Verified Results

```bash
cd ~/sheep-adwaita
./mvnw test
```

Unit tests (25 tests, all passing) cover:
- `ModManifestTest`: validates `mod.json` `schemaVersion: 3`, `environment: "*"`, entrypoint class, dependency ranges, license metadata, and absence of mixins/jars/scripts.
- `ThemeTokensTest`: light/dark canonical colors, derived state colors, radii/borders/focus rings/spacing/typography/touch targets, contrast, mode parsing and switching.
- `ColorMathTest`: ARGB channels, blending, alpha, luminance and WCAG contrast, hex formatting.
- `ThemePreferencesTest`: default persistence, mode/language save/reload, switching logic, invalid-value fallback, save-failure false return.
- `LayoutSpecTest`: 1920x1080 demo window bounds, sidebar/content widths, dialog width bounds, touch targets, 16:9 and 20:9 mobile FitViewport scaling/margins, grid columns.
- `DemoStringsTest`: every copy key has non-empty Chinese and English values, representative Chinese/English differences, `{0}` parameter substitution, missing-language fallback.

Build and static validation (executed in this environment):
- PC JAR built successfully: `~/sheep-adwaita/target/sheep-adwaita-1.0.0.jar`
- Android conversion succeeded: `~/sheep-adwaita/target/sheep-adwaita-1.0.0-android.jar` (one `classes.dex`, 83 classes, no `.class`)
- All 83 PC class files have bytecode major version 52 (Java 8)
- PC class and DEX string scans found no forbidden references such as `java/awt`, `javax/swing`, `NativeUi`, `NativeMenu`, Mixin, Nashorn/`javax/script`
- Used `SheepApi`/UI APIs were checked against the 0.9.7 Android `sheep-api.jar`

Unverified items (stated honestly):
- The PC game client was not launched in this environment, so actual in-game rendering, clicking, screenshots, and repeated-click runs were not verified;
- The DEX JAR was not loaded on a real Android device or emulator (only `pack-mod` conversion, package structure checks, and static compliance checks were performed).

---

## 9. License and Compliance

- This repository is dual-licensed:
  1. **GPL-3.0-or-later**: full terms in [LICENSE](LICENSE).
  2. **Sheep Authorized Closed-Source License**: full terms in [LICENSE-CLOSED-SOURCE.md](LICENSE-CLOSED-SOURCE.md); prior written authorization is required, copyright and attribution must be retained, authorization does not automatically pass to downstream recipients, and without authorization the work must be open-sourced under GPL-3.0-or-later.
- No GTK/libadwaita source code, icons, fonts, or screenshot assets are used; only an independent visual-style implementation is provided.
- Original game files are not modified; no game resources, APKs, or font files are included.
- All UI uses the shared `sheep.api.ui` Scene2D API; Chinese text uses the game's bundled CJK font; no PC-only UI APIs, Mixin/ASM, Nashorn, AWT, or Swing are used.
- Contribution and derivative-project requirements are in [CONTRIBUTING.en.md](CONTRIBUTING.en.md); security and support are in [SECURITY.en.md](SECURITY.en.md) and [SUPPORT.en.md](SUPPORT.en.md).
