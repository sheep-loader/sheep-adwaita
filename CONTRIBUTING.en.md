[中文](CONTRIBUTING.md) | [English](CONTRIBUTING.en.md)

# Contributing and Change Requirements

These requirements apply to the code, documentation, scripts, examples, and release process of the `sheep-adwaita` project (a PC + Android UI theme and component-library mod built on `sheep-loader` / `sheep-api`).

## 1. Basic principles

- Small changes (typos, documentation fixes, behavior-preserving local refactors, additional tests) can be submitted directly as an issue or pull request.
- **Before starting any "large change, core change, or roadmap change", you must first notify the maintainer `sheep_mc`, explain the plan, and obtain explicit confirmation.** Do not change, merge, or release first and notify afterward.
- Urgent security vulnerabilities may be fixed with the minimal necessary change first, but the maintainer should be notified as soon as possible afterward and the change description completed.
- Before submitting, make sure no original game files, copyrighted assets, private keys, or unrelated build artifacts are brought into the repository.

## 2. Cases that require advance notice to `sheep_mc`

### 2.1 Large changes

Including but not limited to:

- rewriting, splitting, merging, or wholly replacing theme tokens, widget factories, demo pages, or build modules;
- batch renaming, moving, or deleting large numbers of files, classes, packages, or public interfaces;
- replacing the build system, third-party dependencies, runtime libraries, or packaging/release processes;
- changing system-level flows such as installation, upgrades, config persistence, resource lifecycle, diagnostics, or screen replacement;
- large-scale changes to public APIs, theme tokens, widget contracts, mod formats, or cross-platform compatibility policy;
- changes with significant impact on performance, compatibility, startup behavior, or user upgrade paths.

### 2.2 Core changes

Here, "core" refers to **key code that determines how the theme system, widget library, and dual-platform compatibility work**, not a blanket rule based on directories. Typical examples include:

- theme mode, language, config persistence, listeners, and resource-cache lifecycle in `AdwaitaTheme`;
- canonical colors, corner radii, borders, focus rings, spacing, and typography contracts in `ThemeTokens` / `ThemeMode`;
- procedural texture generation, NinePatch handling, caching, and disposal in `AdwaitaDrawables`;
- public factory methods, interaction states, and focus/accessibility behavior in `AdwaitaUi` and widget classes;
- `mod.json`, caching, font fallback, cross-mod reuse conventions, and PC/Android compatibility boundaries.

Criterion: **Does this change alter the public behavior of the theme/widgets, the resource lifecycle, or the dual-platform compatibility commitment?**
Fixing a single widget detail, wording, or documentation/test is not a "core change"; however, if its scale or impact is large, advance notice is still required under 2.1 "large changes".

### 2.3 Roadmap changes

Including but not limited to:

- removing or weakening the shared `sheep-api` Scene2D UI route in favor of PC-only APIs, Mixin/ASM, or Android-only implementations;
- changing the positioning, name, Mod ID, package name, repository structure, or branching strategy of the theme/widget library and demo;
- changing the license, closed-source licensing policy, contributor agreement, or release/distribution methods;
- starting another theme/loader fork that may become a replacement for or split from the official ecosystem.

## 3. Notification method and content

Notification channels (choose one; written records are recommended as well):

- Mention `@sheep-mc` in a GitHub issue or pull request;
- QQ: `2138896671` (`sheep_mc`);
- Other written channels confirmed by the maintainer.

At minimum, explain:

```text
Change type: large change / core change / roadmap change
Change content and reason:
Affected modules/files:
Compatibility impact on PC / Android / API / visual behavior:
Migration or rollback plan:
Test plan and risks:
Estimated time:
```

Before the maintainer confirms, do not merge core/roadmap changes on your own; the maintainer has the right to request splitting the change, adding compatibility/migration plans, adding tests, or rejecting changes that do not fit the project's open roadmap. The maintainer has the right to revert, decline to merge, or omit from future releases any core/roadmap change merged without confirmation.

## 4. Pull request requirements

- Explain what changed, why, and the scope of impact;
- Core changes must include corresponding unit tests or offline validation, and at minimum ensure `mvn test` passes;
- Changes involving theme tokens, widget APIs, dual-platform compatibility, builds, or releases must update the relevant documentation and changelog;
- Do not mix unrelated large-scale refactoring into one pull request;
- Changes that remove or bypass licenses, attribution, release guards, or security checks will not be accepted without maintainer confirmation.

## 5. Mod authors and derivative projects

- Authors of ordinary mods using the public `sheep-api`, data formats, rules, or examples do not need to report ordinary mods to `sheep_mc`.
- For forks, secondary development, or closed-source derivatives based on this project: before modifying the core or changing the technical roadmap, you must likewise notify `sheep_mc`; closed-source distribution must first obtain written authorization under `LICENSE-CLOSED-SOURCE.md`.
- Derivative versions must retain `Based on sheep-loader`, copyright notices, and license notices; they must not impersonate the official version or use the licensor's name as an endorsement; and their documentation must clearly state their unofficial status, technical differences from upstream `sheep-adwaita`, and their own feedback channels, so users do not report derivative issues to the official project.
- Matters related to release, distribution, or closed-source authorization are governed by `LICENSE`, `LICENSE-CLOSED-SOURCE.md` in the repository root and any separately signed written authorization; this file does not replace or expand the rights granted by the licenses.

## 6. Contribution licensing

Unless otherwise agreed in writing with `sheep_mc`, external contributions are provided under `GPL-3.0-or-later` by default. If you want a contribution included in the closed-source licensed version or dual-licensed distribution, you must confirm separately in writing with `sheep_mc`.
