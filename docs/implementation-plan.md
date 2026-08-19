# Centra Implementation Plan

## Phase 0 - Repository Audit

Do not implement features.

Inspect:

- Gradle
- AndroidManifest
- package structure
- existing Activities
- existing Compose setup
- BlockerService
- AppPreferences
- AppUtils
- permissions
- current navigation
- current UI
- current build configuration

Goal:

Understand the existing project before modifying it.

Deliver:

- architecture assessment
- list of existing files
- list of risks
- migration plan

---

# Phase 1 - Foundation

Implement:

- package structure
- application navigation
- main sections
- Agenda
- Pomodoro
- Focus

Do not implement the complete features yet.

Goal:

Establish application shell.

Verify:

./gradlew assembleDebug

---

# Phase 2 - Room

Implement:

- Room database
- entities
- DAOs
- database
- repositories
- migrations

Entities:

Habit
HabitCategory
HabitSchedule
HabitCompletion
FixedEvent
FixedEventSchedule

Add database tests.

---

# Phase 3 - Categories

Implement:

- default categories
- custom categories
- category persistence
- category selection

Test deletion/reassignment behavior.

---

# Phase 4 - Habits

Implement:

Create habit
Edit habit
Delete habit
Recurring weekly schedules
Different times per day
Start date
Optional end date
Completion

Do not implement drag-and-drop.

---

# Phase 5 - Fixed Events

Implement:

Create event
Edit event
Delete event
Recurring weekly schedules
Different times per day
Start date
Optional end date

---

# Phase 6 - Calendar

Implement weekly calendar.

Requirements:

- 7 days
- current day
- current week
- horizontal scrolling
- vertical scrolling
- habits
- events
- completed state
- tap empty slot
- tap existing block

This is the most important UI phase.

---

# Phase 7 - List View

Implement:

Calendar/List toggle.

List must consume the same calendar data as the calendar.

Do not duplicate business logic.

---

# Phase 8 - Notifications

Implement:

Habit notifications
Event notifications

Configurable lead time.

Options:

At time
5 min
10 min
15 min
30 min
60 min

Support disabling.

---

# Phase 9 - Pomodoro

Implement:

Timer
Circular progress
Focus
Short break
Long break
Automatic mode
Manual mode
Configuration
Sound
Vibration
Notifications
Background accuracy

Add tests.

---

# Phase 10 - Focus Integration

Integrate existing FocusColors functionality.

Do not rewrite core functionality.

Add Focus as a navigation destination.

Run regression tests.

---

# Phase 11 - UX Refinement

Review:

- typography
- spacing
- colors
- calendar readability
- current day emphasis
- completed habits
- empty states
- forms
- accessibility
- dark mode if supported

Do not add unnecessary visual stimulation.

---

# Phase 12 - Testing

Test:

- database persistence
- application restart
- habit completion
- recurring schedules
- different schedules by weekday
- deleting habits
- deleting events
- notifications
- Pomodoro
- backgrounding
- screen lock
- Focus module

---

# Phase 13 - Final Audit

Check:

- No backend
- No accounts
- Offline operation
- No broken Focus functionality
- No unnecessary dependencies
- No compilation warnings that matter
- Tests pass
- APK builds
- README updated
