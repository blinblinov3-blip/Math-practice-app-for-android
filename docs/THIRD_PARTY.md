# Third-party components

| Component | Version | Licence | Where | Size impact (release APK) |
|---|---|---|---|---|
| Symja / matheclipse-core (+ apfloat, hipparchus, guava, janino, kryo, javapoet …) | 3.2.0 | LGPL-3.0 per its POM; parent project lists GPL-3.0 too (see below) | `implementation` in `app/build.gradle.kts` | ≈ +7.4 MB |
| KaTeX | 0.19.1 | MIT (`assets/katex/LICENSE.txt`) | `app/src/main/assets/katex/` | ≈ +0.4 MB |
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
