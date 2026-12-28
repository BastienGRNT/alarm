package com.crystal.alarm.presentation.main

import android.content.Intent

/** Screens a widget can open directly. */
enum class Shortcut(val route: Any) {
    Editor(EditorRoute),
    RegisterCode(RegisterCodeRoute),
    History(HistoryRoute),
    ;

    companion object {
        const val EXTRA = "shortcut"

        fun from(intent: Intent): Shortcut? = intent.getStringExtra(EXTRA)?.let { name -> entries.find { it.name == name } }
    }
}
