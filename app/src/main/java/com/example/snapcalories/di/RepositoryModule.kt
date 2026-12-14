package com.example.snapcalories.di

import com.example.snapcalories.data.repository.FoodEntryRepositoryImpl
import com.example.snapcalories.domain.repository.FoodEntryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Why: classes ask for the `FoodEntryRepository` interface, and an interface can't be created.
// This tells Hilt which real class to hand them.
// `@Binds` = "for this type (return), use that one (parameter)". No body is needed, so the function
// and the class are `abstract`. `@Provides` is for when you have to write the building code yourself.
// `@Singleton` = one shared repository for the whole app.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFoodEntryRepository(impl: FoodEntryRepositoryImpl): FoodEntryRepository
}