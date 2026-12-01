# Development Environment

Only items verified on 2026-12-01 are listed as installed.

## Toolchain
| Tool | Version | Source | Status |
|---|---|---|---|
| Eclipse Temurin JDK | 21.0.13 (`javac 21.0.13.1`) | winget `EclipseAdoptium.Temurin.21.JDK` (installed after UAC approval) | Installed, verified |
| Maven (via Maven Wrapper `mvnw`) | 3.9.9 | Wrapper generated with official Apache binary (SHA-512 checked); wrapper downloads from Maven Central | Verified (`mvnw -v`) |
| JavaFX | 21.0.5 | Maven Central `org.openjfx:javafx-controls` | Verified (window "SURVIVE: AI" opened via `javafx:run`) |
| JUnit Jupiter | 5.10.3 | Maven Central | Verified (1 smoke test passed) |
| javafx-maven-plugin | 0.0.8 | Maven Central | Verified |
| Git | 2.50.1, user configured | pre-installed | Verified |
| VS Code | present (`code` on PATH) | pre-installed | Present |
| Old Java 8 JRE | 1.8.0_401 | pre-installed | Not used; can shadow JDK 21 in PATH — set `JAVA_HOME` (see CLAUDE.md) |

Machine `JAVA_HOME` is set to the Temurin 21 folder; Machine PATH contains its `bin`, but Oracle's `javapath` (Java 8) may precede it in some shells.

## Skills / plugins / connectors
| Item | Decision | Reason |
|---|---|---|
| Project skills in `.claude/skills/` (java-search-standards, javafx-ui-conventions, junit-testing-standards) | Created (local files) | Capture project conventions |
| Built-in `/code-review`, `/simplify`, `/security-review` | Use as-is | Already available, no install |
| Anthropic `code-review` plugin | Not installed | Duplicates built-in `/code-review`, PR-oriented |
| "Java Backend Skills" (community) | Not installed | Spring/backend focus, unrelated to JavaFX game; community source |
| Superpowers | Not found in searched catalog | Not installed |
| GitHub connector | Not configured | Needs your OAuth; only if you want a remote repo |
| Context7 | Not configured | Not needed yet |

## Setup checklist
- [x] JDK 21 installed
- [x] Maven Wrapper working
- [x] JavaFX window launches
- [x] Git repo initialised (local)
- [x] First tests green
- [ ] (Optional, you) Create GitHub repo and approve connector
- [ ] (Optional, you) Provide team photos/character references if wanted
