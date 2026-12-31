package com.eberjohns.memento.app.di

import com.eberjohns.memento.app.feature.home.HomeViewModel
import com.eberjohns.memento.app.feature.notes.NoteDetailViewModel
import com.eberjohns.memento.app.feature.notes.NotesListViewModel
import com.eberjohns.memento.app.feature.trash.TrashViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    viewModel { HomeViewModel(noteRepository = get(), draftStore = get()) }
    viewModel { NotesListViewModel(noteRepository = get()) }
    viewModel { (noteId: String) -> NoteDetailViewModel(noteId = noteId, noteRepository = get()) }
    viewModel { TrashViewModel(noteRepository = get()) }
}
