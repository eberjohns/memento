package com.eberjohns.memento.app.di

import com.eberjohns.memento.app.feature.backup.BackupViewModel
import com.eberjohns.memento.app.feature.diary.DiaryViewModel
import com.eberjohns.memento.app.feature.home.HomeViewModel
import com.eberjohns.memento.app.feature.notes.NoteDetailViewModel
import com.eberjohns.memento.app.feature.notes.NotesListViewModel
import com.eberjohns.memento.app.feature.plan.PlanViewModel
import com.eberjohns.memento.app.feature.search.SearchViewModel
import com.eberjohns.memento.app.feature.trash.TrashViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    viewModel { HomeViewModel(noteRepository = get(), draftStore = get(), searchAndTagRepository = get()) }
    viewModel { NotesListViewModel(noteRepository = get()) }
    viewModel { (noteId: String) ->
        NoteDetailViewModel(
            noteId = noteId,
            noteRepository = get(),
            searchAndTagRepository = get(),
            relationRepository = get(),
            eventRepository = get(),
        )
    }
    viewModel { TrashViewModel(noteRepository = get()) }
    viewModel { SearchViewModel(searchAndTagRepository = get()) }
    viewModel {
        BackupViewModel(
            context = androidContext(),
            backupRepository = get(),
            noteRepository = get(),
            searchAndTagRepository = get(),
        )
    }
    viewModel {
        PlanViewModel(
            context = androidContext(),
            planRepository = get(),
            eventRepository = get(),
            intakeRepository = get(),
        )
    }
    viewModel { DiaryViewModel(diaryRepository = get()) }
}
