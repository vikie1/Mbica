package io.vikie1.github.mbica

import android.app.Application

class MbicaApplication: Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = MbicaApplicationContainer(this)
    }
}