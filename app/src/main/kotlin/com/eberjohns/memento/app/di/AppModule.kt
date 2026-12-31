package com.eberjohns.memento.app.di

import com.eberjohns.memento.app.feature.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    viewModel { HomeViewModel(noteRepository = get(), draftStore = get()) }
}
