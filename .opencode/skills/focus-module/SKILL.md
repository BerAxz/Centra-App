# Focus Module Skill

CRITICAL:

Do not rewrite the existing FocusColors functionality.

Preserve:

- grayscale
- WRITE_SECURE_SETTINGS
- app blocking
- UsageEvents
- ForegroundService
- overlay
- permissions

Focus integration should primarily be navigation/UI integration.

Before modifying Focus code:

1. Read all relevant files.
2. Understand behavior.
3. Check Manifest.
4. Check Gradle.
5. Check permissions.
6. Check service lifecycle.

Any modification must have a concrete reason.

Regression testing is mandatory after integration.
