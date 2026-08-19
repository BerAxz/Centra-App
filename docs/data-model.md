# Centra Data Model

## Habit

Represents the definition of a recurring habit.

Fields:

- id
- name
- description
- categoryId
- startDate
- endDate nullable
- isActive
- createdAt
- updatedAt

Do not store completion here.

---

## HabitCategory

Fields:

- id
- name
- color
- isDefault
- createdAt

Default categories:

- Universidad
- Ejercicio
- Salud
- Personal
- Trabajo
- Hogar
- Otros

---

## HabitSchedule

Represents when a habit occurs.

Fields:

- id
- habitId
- dayOfWeek
- startTime
- endTime

A habit may have multiple schedules.

Example:

Habit:
Estudiar

Schedules:

MONDAY 18:00-20:00
WEDNESDAY 16:00-18:00
FRIDAY 19:00-21:00

---

## HabitCompletion

Represents whether a specific occurrence was completed.

Fields:

- id
- habitId
- date
- completedAt

Unique constraint:

habitId + date

---

## FixedEvent

Represents a recurring event.

Fields:

- id
- name
- description
- startDate
- endDate nullable
- isActive
- createdAt
- updatedAt

---

## FixedEventSchedule

Fields:

- id
- eventId
- dayOfWeek
- startTime
- endTime

A fixed event can have multiple weekly schedules.

---

## Pomodoro

Pomodoro configuration can use DataStore.

Suggested values:

- focusDurationMinutes
- shortBreakMinutes
- longBreakMinutes
- sessionsBeforeLongBreak
- automaticMode
- soundEnabled
- vibrationEnabled

The current timer state should not be treated as persistent user data unless required for background recovery.

---

## Notification Configuration

Notification settings may be represented by:

- enabled
- minutesBefore

For habits/events, notification configuration can belong to the schedule or parent item depending on implementation.

The implementation must support different notification timing per recurring item if the product UI allows it.
