# Centra Pomodoro

## Purpose

Pomodoro is an independent productivity timer.

It is NOT connected to habits or events.

---

## Configuration

User can configure:

Focus:
default 25 minutes

Short break:
default 5 minutes

Long break:
default 15 minutes

Sessions before long break:
default 4

---

## Modes

### Automatic

After a phase ends:

Focus
→ Short Break
→ Focus
→ Short Break
→ Focus
→ Short Break
→ Focus
→ Long Break
→ Focus

The next phase starts automatically.

---

### Manual

After a phase ends:

The timer stops.

The user must press Start to begin the next phase.

---

## Timer

Display:

Circular progress

Remaining time

Current phase

Example:

        24:37

       circular
       progress

        FOCUS

        PAUSE

---

## Controls

Depending on state:

- Start
- Pause
- Resume
- Reset

---

## Phase Completion

When a phase finishes:

- Sound
- Vibration
- Notification if appropriate

Focus completion:

Focus → Break

Break completion:

Break → Focus

---

## Background Behavior

The timer must continue accurately when the app is backgrounded.

Do not rely on a Compose coroutine alone.

The implementation must account for:

- lifecycle changes
- backgrounding
- screen locking
- application recreation

Time should be calculated based on timestamps rather than counting UI frames.

---

## Accuracy

Do not implement:

remainingTime--

every second

as the source of truth.

Instead:

targetTime - currentTime

should determine the remaining duration.

This avoids timer drift.
