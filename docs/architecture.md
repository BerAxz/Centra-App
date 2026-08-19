# Centra Architecture

## 1. Goal

Centra is an offline-first Android application.

There is no backend.

All user data lives locally on the device.

The application should remain fully functional without Internet access.

---

## 2. High-Level Architecture

Recommended architecture:

UI
↓
ViewModel
↓
Use Cases / Domain
↓
Repository
↓
Room / DataStore

The Focus module is treated as an existing subsystem and should be integrated with minimal modification.

---

## 3. Suggested Package Structure

com.centra.app/

    core/
        common/
        time/
        notification/
        ui/

    data/
        local/
            database/
            dao/
            entity/
        repository/

    domain/
        model/
        repository/
        usecase/

    feature/
        agenda/
        habits/
        events/
        pomodoro/
        focus/

    navigation/

    ui/
        theme/

---

## 4. Agenda

Agenda is the primary feature.

It combines:

- Habit occurrences
- Fixed event occurrences

into a single calendar representation.

The calendar should not store generated occurrences permanently.

Recurring schedules are stored.

Occurrences are calculated for the requested date range.

---

## 5. Recurrence

Habits and events repeat weekly.

A schedule contains:

- Parent item ID
- Day of week
- Start time
- End time
- Optional start date
- Optional end date

Example:

Monday
18:00
20:00

Wednesday
16:00
18:00

The same habit can therefore have different times on different days.

---

## 6. Completion

Completion belongs to an occurrence.

Example:

Habit ID:
42

Occurrence date:
2026-08-18

Completed:
true

This must be represented independently from the habit definition.

---

## 7. Persistence

Room:

- Habits
- Categories
- Habit schedules
- Habit completions
- Events
- Event schedules

DataStore:

- Pomodoro configuration
- UI preferences
- Calendar preferences
- Notification defaults

---

## 8. No Backend

Do not introduce:

- REST APIs
- Authentication
- Cloud database
- User accounts
- Cloud synchronization

unless explicitly requested in a future version.

---

## 9. State Management

Use ViewModels and StateFlow.

UI should render state.

UI should not directly access Room.

Avoid global mutable state.

---

## 10. Time

Use java.time APIs.

Prefer:

- LocalDate
- LocalTime
- LocalDateTime
- DayOfWeek
- Duration

Avoid deprecated Date/Calendar APIs unless an Android API compatibility requirement makes it necessary.

---

## 11. Time Zone

Schedules are local device schedules.

The application does not need server time.

Use the device's current local timezone.

---

## 12. Calendar Domain Model

The UI should not directly render database entities.

Create presentation/domain models such as:

CalendarItem

    id
    type
    title
    startDateTime
    endDateTime
    category
    completed

where:

type = HABIT | EVENT

This allows the calendar to display both concepts consistently without merging their database models.
