package com.pylearn.app

import android.app.Application
import com.pylearn.app.data.repository.DataInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PyLearnApplication : Application() {

    @Inject
    lateinit var dataInitializer: DataInitializer

    override fun onCreate() {
        super.onCreate()
        // Заполняем базу учебными данными при первом запуске
        dataInitializer.initializeIfEmpty()
    }
}
