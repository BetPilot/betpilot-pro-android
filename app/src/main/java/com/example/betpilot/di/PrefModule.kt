@file:Suppress("unused")

package com.example.betpilot.di

import android.content.Context
import android.content.Context.MODE_PRIVATE
import com.example.betpilot.managers.PreferenceManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PrefModule {

    @Singleton
    @Provides
    fun provideSharedPreferences(@ApplicationContext appContext: Context) =
        appContext.getSharedPreferences(PreferenceManager.FILE_NAME, MODE_PRIVATE)!!
}