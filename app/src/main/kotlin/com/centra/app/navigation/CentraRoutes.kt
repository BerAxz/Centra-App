package com.centra.app.navigation

object CentraRoutes {
    const val AGENDA = "agenda"
    const val POMODORO = "pomodoro"
    const val FOCUS = "focus"
    const val CATEGORIES = "categories"
    const val HABIT_FORM = "habit_form"
    const val EVENT_FORM = "event_form"

    const val ARG_HABIT_ID = "habitId"
    const val ARG_EVENT_ID = "eventId"
    const val ARG_DAY = "day"
    const val ARG_TIME = "time"

    fun habitForm(habitId: Long?, day: String?, time: String?): String =
        "$HABIT_FORM?$ARG_HABIT_ID=${habitId ?: -1}&$ARG_DAY=${day ?: ""}&$ARG_TIME=${time ?: ""}"

    fun eventForm(eventId: Long?, day: String?, time: String?): String =
        "$EVENT_FORM?$ARG_EVENT_ID=${eventId ?: -1}&$ARG_DAY=${day ?: ""}&$ARG_TIME=${time ?: ""}"
}