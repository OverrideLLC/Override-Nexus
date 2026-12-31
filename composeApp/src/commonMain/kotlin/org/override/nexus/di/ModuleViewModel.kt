package org.override.nexus.di

import org.override.nexus.games.presentation.GameViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val moduleViewModel = module {
    viewModelOf(::GameViewModel)
}
