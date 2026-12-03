# Third-party components

| Component | Version | Licence | Where | Size impact (release APK) |
|---|---|---|---|---|
| Symja / matheclipse-core (+ apfloat, hipparchus, guava, janino, kryo, javapoet …) | 3.2.0 | LGPL-3.0 per its POM; parent project lists GPL-3.0 too (see below) | `implementation` in `app/build.gradle.kts` | ≈ +7.4 MB |
| KaTeX | 0.19.1 | MIT (`assets/katex/LICENSE.txt`) | `app/src/main/assets/katex/` | ≈ +0.4 MB |
| Illustrative Mathematics IM 6–8 Math (first edition), Grade 6 Unit 1 Lesson 1 "Tiling the Plane" | 2017–2019 / 2019 | CC BY 4.0 (IM name and logo excluded) | `assets/course/im-g6/lessons/6.1.1/` (text adapted; diagrams redrawn in Compose) | ≈ +0.1 MB |
| OATutor content-pool format (problems / steps / hint & scaffold pathways, BKT params) | format of OATutor main | MIT (format only; no OATutor content copied) | `assets/course/im-g6/lessons/6.1.1/content-pool/` | — |
| Eedi Misconceptions Graph v1.0 (subset: 16 misconceptions), via Learning Commons Knowledge Graph v1.17.0 | 1.0 | CC BY 4.0 | `assets/course/im-g6/misconceptions/eedi_subset.json` | < 0.1 MB |
| java-fsrs (FSRS-6), ported to Kotlin | 1.0.0 | MIT (header kept in `course/domain/fsrs/Fsrs.kt`) | source port; the real jar is `testImplementation` only, for parity tests | ≈ 0 |
| PhET "Area Builder" HTML5 sim, `area-builder_en.html` | **1.1.35 (pinned)** | CC BY 4.0 (1.1.37+ are CC BY-NC 4.0, so not used) | **Not bundled**: downloaded on first tap into `filesDir/phet/`, SHA-256 checked | 0 MB (1.26 MB download) |
| JSXGraph | 1.14.3 | MIT (`assets/course/jsx/jsxgraph/LICENSE.MIT`) | `assets/course/jsx/` | ≈ +0.3 MB compressed |
| Math Ed (MaE) misconception items | — | MIT | loader only (`course/domain/Mae.kt`); no items fit 6.1.1, test fixture only | 0 MB |
| GeoGebra Apps (deployggb.js, loaded online on tap) | current | GeoGebra licence: **free for non-commercial use only**; commercial use needs a licence from GeoGebra GmbH | Not bundled; loaded from geogebra.org | 0 MB (offline bundle would be ≈ 9–13 MB compressed, 117 MB unpacked) |

## Symja – licence implications

* `matheclipse-core` 3.2.0's own POM and jar manifest declare **LGPL-3.0**; the Symja parent
  project and GitHub repository also list **GPL-3.0**.
* If LGPL-3.0 applies: the app may stay closed-source, but must ship the LGPL text and a
  notice, and must let users replace the library (relinking). R8 currently keeps Symja's
  classes unobfuscated (`-keep class org.matheclipse.**`), but the app itself is minified,
  so meeting the relinking requirement formally needs either the unminified app objects on
  request or shipping the source.
* If the GPL-3.0 reading applies, distributing the APK would require the whole app to be
  GPL-3.0 with source available.
* Not legal advice. Before a commercial or store release, confirm with counsel or remove the
  dependency (one line in `build.gradle.kts` plus `MathEngines.symbolic`; answer checking falls
  back to the built-in exact engine automatically).

## GeoGebra – licence implications

GeoGebra's apps and embed scripts are free for non-commercial use (education, personal).
Any commercial distribution, ads or paid tiers require a GeoGebra commercial licence.

## KaTeX

MIT licence. Fonts and scripts are bundled unmodified.

## 8.0 pilot course (one lesson)

* **IM 6–8 Math** — "IM 6–8 Math was originally developed by Open Up Resources and authored by
  Illustrative Mathematics®, and is copyright 2017-2019 by Open Up Resources. It is licensed under the
  Creative Commons Attribution 4.0 International License (CC BY 4.0). Adaptations and updates to IM 6–8
  Math are copyright 2019 by Illustrative Mathematics, and are licensed under CC BY 4.0. The Illustrative
  Mathematics name and logo are not subject to the Creative Commons license." Source:
  https://im.kendallhunt.com/MS/teachers/1/1/1/index.html. Changes: rewritten for a phone; Short/Full paths;
  diagrams redrawn by the app (no IM images); practice problems turned into gradable questions (IM wording
  where possible); new questions, hints and feedback; the 1.3 cool-down and IM answer keys are not used.
  The notice and changes are shown in-app (lesson chooser and Settings › Credits).
* **Eedi** — "Eedi Misconceptions Graph v1.0" (c) 2026 Eedi Ltd., CC BY 4.0, https://www.eedi.com; Knowledge
  Graph provided by Learning Commons under CC BY 4.0. Subset only, descriptions unchanged. Credited under
  every misconception feedback box and in Credits.
* **PhET** — Area Builder 1.1.35 by PhET Interactive Simulations, University of Colorado Boulder, CC BY 4.0,
  https://phet.colorado.edu. Only PhET's published single-file `_en.html` is used, never PhET source (GPL).
  It runs in a sandboxed WebView: every request goes through `CourseWebHost` (only the bundled JSXGraph pages
  and the cached sim file are served; PhET analytics `yotta`, Google Tag Manager and update checks get 403),
  plus a Content-Security-Policy with `connect-src 'self'`, blocked service workers and `?yotta=false`.
  Builds after 1.1.35 changed to CC BY-NC 4.0; the app pins 1.1.35 by URL, size and SHA-256.
* **java-fsrs** — MIT, Open Spaced Repetition. Ported line for line; `FsrsParityTest` checks the port
  against the real 1.0.0 jar.
* **JSXGraph** — MIT, bundled unmodified.
* **OATutor** — MIT. Only the JSON layout is followed; extensions are documented in `docs/COURSE_PILOT.md`.
