# Room Skill

Use Room for structured persistent data.

Entities:

Habit
HabitCategory
HabitSchedule
HabitCompletion
FixedEvent
FixedEventSchedule

Rules:

- Use foreign keys where appropriate.
- Use indexes where queries require them.
- Use unique constraints for occurrence completion.
- Use migrations for schema changes.
- Never silently delete unrelated data.
- Test DAOs.

Habit completion must be date-specific.

Do not store "completed" as a permanent property of Habit.
