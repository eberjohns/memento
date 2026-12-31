package com.eberjohns.memento.data.repository

import android.content.Context
import com.eberjohns.memento.core.repository.DraftStore
import com.eberjohns.memento.core.repository.NoteDraft

class SharedPrefsDraftStore(context: Context) : DraftStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadDraft(): NoteDraft {
        return NoteDraft(
            title = prefs.getString(KEY_TITLE, "") ?: "",
            body = prefs.getString(KEY_BODY, "") ?: "",
        )
    }

    override fun saveDraft(draft: NoteDraft) {
        prefs.edit()
            .putString(KEY_TITLE, draft.title)
            .putString(KEY_BODY, draft.body)
            .apply()
    }

    override fun clearDraft() {
        prefs.edit().remove(KEY_TITLE).remove(KEY_BODY).apply()
    }

    private companion object {
        const val PREFS_NAME = "memento_drafts"
        const val KEY_TITLE = "capture_title"
        const val KEY_BODY = "capture_body"
    }
}
