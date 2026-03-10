package com.privacylens.app.di

import android.content.Context
import androidx.room.Room
import com.privacylens.app.dao.PrivacyLensDao
import com.privacylens.app.database.PrivacyLensDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PrivacyLensDatabase {
        return Room.databaseBuilder(
            context,
            PrivacyLensDatabase::class.java,
            "privacylens_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideDao(database: PrivacyLensDatabase): PrivacyLensDao {
        return database.privacyLensDao()
    }
}
