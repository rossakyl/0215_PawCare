package com.example.pawcare

import android.app.Application
import com.example.pawcare.di.AppContainer

class PawCareApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}