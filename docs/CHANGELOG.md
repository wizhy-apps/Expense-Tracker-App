# Changelog — Wizhy Expense

All notable changes to this project will be documented in this file.

## [1.1.1-opt] - 2026-12-23 (Surgical Dead-Code Removal & Performance Optimization)
### Changed & Fixed
- **Dead-Code Removal:** Removed unused `value class Money`, unused `CategoryBarChart.currencyCode` parameter, unused `DashboardUiState` fields (`accounts`, `categoryBreakdown`, `budgetSummaries`, `hasAnyTransactions`) and `BudgetUiState.previousPeriodHistory` with their wasted computations, 6 unused `strings.xml` entries, and 3 unused Compose imports (`defaultMinSize`, `width`, `clip`).
- **Performance & Main-Thread Safety:** Moved avatar decode, downsampling (`inJustDecodeBounds` + `inSampleSize`), crop, and WebP compression off the Main thread onto `Dispatchers.IO` (`EditProfileScreen`, `DashboardScreen`, `SettingsScreen`). Moved `ExportEngine.generateCsv` onto `Dispatchers.IO`. Added `.flowOn(Dispatchers.Default)` to `DashboardViewModel`, `BudgetViewModel`, and `StatisticsViewModel` combine chains. Cached `NumberFormat.getIntegerInstance(locale)` per thread/locale in `MoneyCalculator.format`. Memoized `InteractiveDonutChart` geometry/`Stroke`/pointer keys and `WizhySplitAmountText` `AnnotatedString`.
- **Packaging, Icons & Repo Hygiene:** Added `localeFilters += listOf("en")` and `META-INF/{AL2.0,LGPL2.1}` excludes in `app/build.gradle.kts`; migrated `DashboardScreen` to `Icons.AutoMirrored.Outlined.ReceiptLong`; added `*.zip` to `.gitignore`; updated GitHub URL in `PROJECT_LANDSCAPE.md`.

## [1.1.0-lavender-ui] - 2026-12-21 (Premium Lavender UI Redesign — Phases 1–6)
### Added & Updated
- **Theme & Navigation Shell (Phase 1):** Switched default theme to airy **Light Lavender** (`#7C5CFC`, `#F6F6FA`, `#FFFFFF`) with matching **Dark Lavender** option. Added `WizhyIcons.kt`, `WizhyIconTile`, `WizhyCircularBackButton`, `WizhySegmentedPillToggle`, `WizhyMonthPickerPill`, `WizhySplitAmountText`, and `WizhyNotchedBottomBar` (4 tabs: `Home`, `Report`, `Plan`, `Settings` + centered floating Lavender `+` FAB).
- **Data Layer (Phase 2):** Added Room `v1 → v2` non-destructive `MIGRATION_1_2` with `GoalEntity`, `GoalDao`, `GoalRepository`, `GoalProgressCalculator`, and unit tests. Added optional backwards-compatible `goals` support to `BackupDao`/`BackupEngine`. Added 100% offline local profile fields (`firstName`, `lastName`, `email`, `avatarPath`) to `UserPreferencesRepository`.
- **Home Screen (Phase 3):** Curved lavender gradient hero header, avatar + wallet badge, frosted month pill, notification bell sheet (budget alerts >=75% + quick menu), split-opacity balance, weekly delta pill, rounded white `"Your Money"` panel, Income/Expenses cards, dark `"Your insight is ready | View Report >"` bar, and date-grouped transactions with colorful category icon tiles.
- **Report Screen (Phase 4):** Interactive Compose `Canvas` segmented Donut chart with floating black `%` tooltip pill, Bar chart toggle, `Expenses | Income` pill toggle, month selector, and category breakdown cards with `vs last month` delta pills.
- **My Plan Screen (Phase 5):** Featured Goal card with striped progress bar, dot knob, schedule status strip, Add Funds/Delete menu, plus Budget cards with circular percentage rings.
- **Add Expense, Select Category, Settings & Edit Profile (Phase 6):** Custom T9 numeric keypad, horizontal category chips + `More` opening 4-column `SelectCategoryScreen` grid with search & `+ Add` custom category; Settings with offline profile card, purple `100% Offline Vault` banner, grouped cards, `EditProfileScreen` with local `PickVisualMedia` avatar saved as `profile_avatar.webp`, and Lavender gradient harmonization on `OnboardingScreen`.

## [1.0.0-ui-phase1] - 2026-12-21 (Onboarding Redesign & WebP Assets)
### Added & Updated
- Added 4 optimized **WebP** illustrations in `app/src/main/res/drawable-nodpi/` (`quality=86`, `method=6`, `31.0 KB` total): `onboarding_welcome.webp` (`512×512`, `12.5 KB`), `onboarding_currency.webp` (`384×384`, `8.2 KB`), `onboarding_account.webp` (`384×384`, `5.6 KB`), and `onboarding_lock.webp` (`384×384`, `4.7 KB`).
- Redesigned `OnboardingScreen.kt` with a 4-segment progress bar, `@string/app_name` welcome hero + 3 icon-backed feature highlight cards, selectable currency cards with symbol badges & check indicators, live account preview card with icon-backed account-type chips, and a cleaner App Lock card with biometric `Switch`.
- Verified `assembleDebug` and `testDebugUnitTest` (`BUILD SUCCESSFUL`).

## [1.0.0-validated] - 2026-11-28 (Phase 10: Final Release Validation)
### Validated
- Verified `app-release.aab` (`4,813,391` bytes, R8-minified, resource-shrunk, `targetSdk = 36`, `versionCode = 1`, `versionName = "1.0.0"`).
- Verified consistency across `AndroidManifest.xml`, `PRIVACY_DATA_MAP.md`, `PRIVACY_POLICY.md`, and `PLAY_STORE_LISTING.md`.
- Created `docs/FINAL_RELEASE_VALIDATION.md` with internal/closed testing steps and final pre-submission checklist.

## [1.0.0] - 2026-11-28 (Phase 9: Google Play Production Preparation)
### Added & Updated
- Set `versionName = "1.0.0"` (`versionCode = 1`, `targetSdk = 36`) and configured optional `keystore.properties` release signing in `app/build.gradle.kts`.
- Added `<monochrome>` layer to adaptive launcher icons (`ic_launcher.xml`, `ic_launcher_round.xml`).
- Created `docs/PRIVACY_POLICY.md` and `docs/PLAY_STORE_LISTING.md` (ASO short/full descriptions, Data Safety, Ads, Target Audience, Content Rating, and asset specs).
- Updated `docs/BUILD_AND_SETUP.md` and `docs/PLAY_STORE_RELEASE_CHECKLIST.md`.
- Verified `bundleRelease` (`app-release.aab`), `testDebugUnitTest` (27/27), and `lintDebug`.

## [0.8.0] - 2026-11-28 (Phase 8: Comprehensive Quality Assurance)
### Added & Verified
- Added `Phase8ComprehensiveQaTest` (5 edge-case tests: edit/delete balance recalculation, tag search, exact 50%/100% budget thresholds, month-end/end-date recurring progression, and large-amount bounds).
- Completed Manifest, Permission, and Log security audit (0 `Log.*` / `println` leaks, `allowBackup="false"`, only `USE_BIOMETRIC` permission).
- Verified `assembleDebug`, `assembleRelease` (with R8 minification & resource shrinking), `testDebugUnitTest` (27/27 passed), `lintDebug`, and `lintVitalRelease`.

## [0.7.0] - 2026-11-28 (Phase 7: Onboarding, Settings & Full Integration)
### Added
- Implemented 4-step skippable `OnboardingScreen` (Welcome & privacy summary, Currency selection, Optional Account + Opening Balance, Optional PIN/Biometric App Lock).
- Implemented full Settings suite: `SettingsScreen`, `AccountsScreen` (with non-destructive archive/unarchive), `CategoriesScreen` (protected system categories + custom category CRUD), `CurrencySettingsScreen`, `AppLockSettingsScreen`, `AboutPrivacyScreen`, and confirmed "Delete All Local Data".
- Removed obsolete `ShellScreens.kt` and integrated all routes cleanly into `MainActivity` and `WizhyDestination`.

## [0.6.0] - 2026-11-28 (Phase 6: Advanced Features)
### Added
- Implemented idempotent Recurring Transactions (`RecurringCalculator`, `RecurringRepository`, `RecurringScreen`) with unique `recurringInstanceKey` deduplication and automatic processing on app startup.
- Implemented CSV and PDF Export (`ExportEngine`) via Android Storage Access Framework with sensitive-data security notice.
- Implemented versioned JSON Backup & Restore (`BackupEngine`, `BackupDao`, `BackupRepository`, `ExportBackupScreen`) with schema validation, confirmation dialog, and atomic `@Transaction` restore.
- Implemented Optional App Lock (`PinHasher` using salted `PBKDF2WithHmacSHA256`, `androidx.biometric:biometric:1.1.0`, `AppLockScreen`) gated in `MainActivity` (`FragmentActivity`).
- Added `Phase6AdvancedFeaturesTest` (4 unit tests) covering recurring idempotency, CSV escaping, backup round-trip/corruption rejection, and salted PIN hashing.

## [0.5.0] - 2026-11-28 (Phase 5: Statistics & Financial Insights)
### Added
- Implemented `StatisticsCalculator` computing weekly daily spending (Mon–Sun), 6-month income vs. expense trends, category breakdown, average daily expense, month-over-month delta, and local rule-based financial insights (excluding transfers).
- Implemented `StatisticsViewModel` and `StatisticsScreen` with custom Jetpack Compose `Canvas` bar charts, key metric cards, category progress bars, insight cards, and empty state.
- Wired `StatisticsScreen` into `MainActivity`.
- Added `Phase5StatisticsTest` (2 unit tests) verifying chart data points, averages, category ranking, and insights.

## [0.4.0] - 2026-11-28 (Phase 4: Budget Management)
### Added
- Implemented `BudgetCalculator` supporting Overall, Category-wise, Weekly, Monthly, and Custom-period budgets, configurable alert thresholds (50/75/90/100%), over-budget detection, and strict exclusion of income and transfers.
- Implemented `BudgetRepository` wired into `AppContainer`.
- Implemented `BudgetViewModel` and `BudgetScreen` with budget creation dialog (including Custom `DateRangePicker`), progress bars, remaining/over-budget status, and previous-period budget history.
- Integrated active budget progress cards onto `DashboardScreen`.
- Added `Phase4BudgetTest` (3 unit tests) covering monthly overall, weekly category boundary, and custom-period budgets.

## [0.3.0] - 2026-11-28 (Phase 3: Transaction Experience & Dashboard)
### Added
- Implemented `DashboardCalculator` (Week/Month/Year/Custom date ranges, income/expense/category breakdown reconciliation, transfer exclusion).
- Implemented `TransactionQueryEngine` (search across description/notes/category/account/tags, type/account/category/date filters, sorting, and Today/Yesterday/date grouping).
- Implemented `DashboardScreen`, `TransactionsScreen`, `AddEditTransactionScreen` (with DatePicker and quick account creation), `TransactionDetailScreen` (with edit & confirmed delete), and their ViewModels.
- Wired all Phase 3 routes into `MainActivity` and `WizhyDestination`.
- Added `Phase3DashboardAndQueryTest` (2 unit tests) verifying reconciliation and query/grouping logic.
- Fixed `Locale.forLanguageTag("en-IN")` deprecation in `Money.kt`.

## [0.2.0] - 2026-11-28 (Phase 2: Database, Accounts & Financial Core)
### Added
- Implemented Room entities (`accounts`, `categories`, `transactions`, `tags`, `transaction_tags`, `budgets`, `recurring_rules`) with foreign keys, indexes, and `Converters`.
- Implemented `AccountDao`, `CategoryDao`, `TransactionDao` (with atomic `@Transaction` tag operations), `BudgetDao`, and `RecurringDao`.
- Implemented `DefaultCategories` seeding 16 system Expense categories and 7 system Income categories on startup.
- Implemented exact `Long` minor-unit financial core: `MoneyCalculator`, `SupportedCurrencies`, `BalanceCalculator`, and `TransactionValidator`.
- Implemented `AccountRepository`, `CategoryRepository`, and `TransactionRepository` wired into `AppContainer`.
- Fixed `Icons.AutoMirrored.Outlined.ReceiptLong` deprecation warnings from Phase 1.
- Added `Phase2FinancialCoreTest` (8 unit tests) covering zero/negative/overflow amounts, multi-currency formatting, transfers, credit card balances, and validation.

## [0.1.0] - 2026-11-28 (Phase 1: Project Foundation & Design System)
### Added
- Configured Android Gradle project (`com.wizhy.expensetracker`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, JDK 17, Gradle 8.9 wrapper).
- Implemented `WizhyExpenseTheme` with Dark (default), Light, and System themes, semantic color tokens, typography (`tnum`), spacing, and shapes.
- Implemented reusable Compose UI components (`WizhyCard`, `WizhyHeroCard`, `WizhyPrimaryButton`, `WizhySectionHeader`, `WizhyEmptyState`, `WizhyErrorBanner`).
- Configured DataStore (`UserPreferencesRepository`) for persisted theme mode and default currency (`INR`), plus Room database skeleton (`AppDatabase`) and `AppErrorHandler`.
- Implemented 5-destination primary bottom navigation (`Home`, `Transactions`, `Statistics`, `Budget`, `Settings`) with Add Transaction FAB and shell screens.
- Added JVM unit tests (`Phase1FoundationTest`) and verified `assembleDebug`, `testDebugUnitTest`, and `lintDebug`.

## [0.0.0] - 2026-11-28 (Phase 0: Discovery & Specification)
### Added
- Initialized repository structure and `.gitignore` (excluding build artifacts, keystores, backups, and archives).
- Created complete Phase 0 product, architecture, data model, design system, navigation, privacy, QA, and release documentation in `docs/`.
- Established `PHASE_STATUS.md` and `DECISION_LOG.md`.
