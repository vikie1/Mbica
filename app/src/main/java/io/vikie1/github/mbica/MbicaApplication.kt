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
        cloudinaryConfig["api_key"] = BuildConfig.CLOUDINARY_API_KEY
        cloudinaryConfig["api_secret"] = BuildConfig.CLOUDINARY_API_SECRET
        cloudinaryConfig["secure"] = true
        MediaManager.init(this, cloudinaryConfig)
    }
}