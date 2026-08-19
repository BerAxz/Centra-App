# Pomodoro Skill

Pomodoro is independent from habits/events.

Modes:

Automatic
Manual

Phases:

Focus
Short Break
Long Break

Use timestamps to calculate remaining time.

Never rely on decrementing an integer once per second as the source of truth.

The timer must remain accurate when:

- app goes background
- screen locks
- Activity recreates

Phase completion:

- sound
- vibration
- notification when appropriate

UI:

- circular progress
- remaining time
- phase name
- minimal controls
