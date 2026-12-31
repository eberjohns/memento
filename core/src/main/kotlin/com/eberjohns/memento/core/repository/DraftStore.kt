package com.eberjohns.memento.core.repository

data class NoteDraft(
    val title: String = "",
    val body: String = "",
)

/**
 * Persists an in-progress capture draft so it survives process death.
 */
interface DraftStore {
    fun loadDraft(): NoteDraft
    fun saveDraft(draft: NoteDraft)
    fun clearDraft()
}
