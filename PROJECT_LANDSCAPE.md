# Project Landscape — Expense Tracker

> **Common Rules:** Always follow `.agents/rules/PROJECT_COMMON_RULES.md` (auto-synced from `4. Apps/PROJECT_COMMON_RULES.md`). This file holds **only Expense Tracker–specific** rules, architecture map, and branding.

---

## 1. App Identity
| Field | Value |
| :--- | :--- |
| **App Name** | Expense Tracker |
| **Package / Application ID** | `com.wizhy.expensetracker` |
| **GitHub Repository** | `https://github.com/wizhy-studio/Expense-Tracker-App` |
| **Active Branch** | `main` |
| **Version / SDKs** | `1.0.0` • `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36` |
| **Status** | In Progress |

---

## 2. App-Specific Rules & Branding
- **Privacy & Security:** Keep all expense data local-first with zero unauthorized telemetry; isolate app lock / security logic inside `security/`.
- **Launcher Icon / Logo:** Follows the global WebP 12-asset rule in `PROJECT_COMMON_RULES.md`. Keep app-specific branding colors and artwork defined in `docs/DESIGN_SYSTEM.md`.

---

## 3. Repository & Package Map
Source root: `app/src/main/java/com/wizhy/expensetracker/`

| Package | Responsibility |
| :--- | :--- |
| `data/` | Local database, DAOs, repositories, migrations |
| `domain/` | Business models, calculations, use cases |
| `security/` | App lock / privacy protection helpers |
| `ui/` | Jetpack Compose screens, components, theme |

---

## 4. Build & Test Commands
```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

---

## 5. Docs Pointer
- **Change History:** `docs/CHANGELOG.md` (read top entries first)
- **Deep Docs (read only when needed):** `README.md`, `docs/ARCHITECTURE.md`, `docs/DATA_MODEL.md`, `docs/DATABASE_MIGRATIONS.md`, `docs/DESIGN_SYSTEM.md`, `docs/FEATURE_SCOPE.md`, `docs/NAVIGATION_FLOW.md`, `docs/PRD.md`, `docs/QA_TEST_PLAN.md`, `docs/QA_REPORTS.md`, `docs/PLAY_STORE_RELEASE_CHECKLIST.md`, `docs/KNOWN_ISSUES.md`, `docs/PHASE_STATUS.md`, `docs/ROADMAP.md`
