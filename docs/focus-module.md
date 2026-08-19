# Centra Focus Module

## Critical Requirement

The existing FocusColors functionality must remain functionally unchanged.

This is legacy/stable functionality.

The goal is integration, not rewriting.

---

## Existing Features

### Grayscale

Uses:

WRITE_SECURE_SETTINGS

and Android secure settings to enable system grayscale.

This requires ADB.

---

### Application Blocking

Existing mechanism:

UsageEvents

- ForegroundService
- Polling
- Overlay Activity

The service checks the foreground application approximately every 500ms.

---

## Existing Components

Potential existing files:

MainActivity.kt
AppListActivity.kt
BlockerOverlayActivity.kt
BlockerService.kt
AppUtils.kt
AppPreferences.kt

The exact files must be inspected before implementation.

---

## Permissions

Existing permissions may include:

WRITE_SECURE_SETTINGS
PACKAGE_USAGE_STATS
SYSTEM_ALERT_WINDOW
QUERY_ALL_PACKAGES
FOREGROUND_SERVICE
POST_NOTIFICATIONS

Do not remove them.

---

## Integration

Focus should become a navigation destination inside Centra.

The internal blocking functionality should continue working as before.

The agent should avoid changing:

- detection logic
- overlay behavior
- blocking behavior
- grayscale behavior
- permission behavior

unless required for Android compatibility or navigation integration.

---

## Regression Checklist

After integration verify:

1. Grayscale activates.
2. Grayscale deactivates.
3. Selected apps can be saved.
4. Study mode starts.
5. Blocked apps display overlay.
6. Back cannot bypass overlay.
7. Study mode stops correctly.
8. Existing permissions still work.
9. Foreground service still starts.
10. App selection still works.
