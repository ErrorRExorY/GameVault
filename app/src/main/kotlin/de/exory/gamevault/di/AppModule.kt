package de.exory.gamevault.di

import de.exory.gamevault.data.remote.GameApi
import de.exory.gamevault.data.repository.GameRepository
import de.exory.gamevault.data.repository.GameRepositoryImpl
import de.exory.gamevault.data.repository.UserRepository
import de.exory.gamevault.data.repository.UserRepositoryImpl
import de.exory.gamevault.ui.viewmodel.GameDetailViewModel
import de.exory.gamevault.ui.viewmodel.UserViewModel
import de.exory.gamevault.ui.viewmodel.OnboardingViewModel
import de.exory.gamevault.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module


val appModule = module {
    single {
        GameApi.retrofitService
    }

    single { CoroutineScope(Dispatchers.IO) }

    single<UserRepository> { UserRepositoryImpl(get()) }
    single<GameRepository> { GameRepositoryImpl(get()) }
    viewModel { HomeViewModel(get()) }
    viewModel { params -> GameDetailViewModel(get(), params.get()) }
    viewModel { OnboardingViewModel(get()) }

    viewModelOf(::UserViewModel)
}