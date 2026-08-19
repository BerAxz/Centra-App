# Centra Calendar

## Main Screen

The weekly calendar is the main screen of Centra.

When opening the application:

- Show current week.
- Show current day.
- Horizontally position the calendar so the current day is centered or close to centered.
- Highlight the current day.

---

## Week

Always display:

Monday
Tuesday
Wednesday
Thursday
Friday
Saturday
Sunday

---

## Navigation

User should be able to move:

- Previous week
- Current week
- Next week

The exact interaction may be implemented with arrows, swipe or date controls.

Keep it minimal.

---

## Calendar Grid

Vertical axis:

time

Horizontal axis:

days

The calendar should support:

- vertical scrolling
- horizontal scrolling when required

---

## Events

Render recurring event schedules into the visible week.

---

## Habits

Render recurring habit schedules into the visible week.

For each visible occurrence, determine completion using HabitCompletion.

---

## Empty Slots

Tap empty slot:

Add Habit
Add Event

The selected day/time is passed into the creation form.

---

## Block Interaction

Habit:

Mark completed
Edit
Delete

Event:

Edit
Delete

---

## List View

List view is an alternative representation of the same weekly data.

It must include both habits and events.

Do not create a separate source of truth for list view.

Both views consume the same calendar domain data.
