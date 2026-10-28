package com.magiclite.calculator

import android.app.Application
import com.magiclite.calculator.di.AppContainer

class MagicApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }
}
