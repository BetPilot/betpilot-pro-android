@file:Suppress("unused")

package com.example.myapplication.helpers.di

import android.content.Context
import android.content.Context.MODE_PRIVATE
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
        appContext.getSharedPreferences("Prefs", MODE_PRIVATE)!!
}