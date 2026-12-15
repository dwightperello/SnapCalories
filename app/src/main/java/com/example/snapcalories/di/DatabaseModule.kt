package com.example.snapcalories.di

import android.content.Context
import androidx.room.Room
import com.example.snapcalories.data.local.AppDatabase
import com.example.snapcalories.data.local.FoodEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Why a module: `AppDatabase` is built by a Room builder and `FoodEntryDao` is an interface,
// so neither can have an `@Inject constructor`. These recipes tell Hilt how to get them.
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // Why @Singleton: opening a database is expensive, and Room only notifies its live `Flow`s
    // about changes made through the same instance. One database for the whole app.
    // `@ApplicationContext` = the context that lives as long as the app (an Activity one would leak).
    // "snapcalories.db" = the file name on the phone; changing it later starts an empty database.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "snapcalories.db").build()

    // No @Singleton needed: the database already hands back the same DAO every time.
    @Provides
    fun provideFoodEntryDao(db: AppDatabase): FoodEntryDao = db.foodEntryDao()
}
