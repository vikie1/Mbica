package io.vikie1.github.mbica

import android.app.Application
import com.cloudinary.android.MediaManager

class MbicaApplication: Application() {
    lateinit var container: AppContainer
    private val cloudinaryConfig: HashMap<String, Any> = HashMap()

    override fun onCreate() {
        super.onCreate()
        container = MbicaApplicationContainer(this)
        cloudinaryConfig["cloud_name"] = BuildConfig.CLOUDINARY_NAME
        cloudinaryConfig["secure"] = true
        MediaManager.init(this, cloudinaryConfig)
    }
}