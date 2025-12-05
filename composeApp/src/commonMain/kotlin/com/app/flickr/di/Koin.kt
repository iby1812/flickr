package com.app.flickr.di

import com.app.flickr.data.remote.api.FlickrApi
import com.app.flickr.data.repository.PhotoRepositoryImpl
import com.app.flickr.domain.repository.PhotoRepository
import com.app.flickr.domain.usecase.GetPhotoInfoUseCase
import com.app.flickr.domain.usecase.GetRecentPhotosUseCase
import com.app.flickr.domain.usecase.SearchPhotosUseCase
import com.app.flickr.presentation.viewmodel.HomeViewModel
import com.app.flickr.presentation.viewmodel.PhotoDetailViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun initKoin(platformModules: List<Module> = emptyList(), appDeclaration: KoinAppDeclaration = {}) {
    startKoin {
        appDeclaration()
        modules(appModule + platformModules)
    }
}

val networkModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
        }
    }
    single { FlickrApi(get()) }
}

val repositoryModule = module {
    single<PhotoRepository> { PhotoRepositoryImpl(get()) }
}

val useCaseModule = module {
    single { GetRecentPhotosUseCase(get()) }
    single { SearchPhotosUseCase(get()) }
    single { GetPhotoInfoUseCase(get()) }
}

val viewModelModule = module {
    single { HomeViewModel(get(), get()) }
    single { PhotoDetailViewModel(get()) }
}

val appModule = listOf(networkModule, repositoryModule, useCaseModule, viewModelModule)
