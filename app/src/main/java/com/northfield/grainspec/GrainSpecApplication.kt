package com.northfield.grainspec

import android.app.Application
import com.google.firebase.FirebaseApp

class GrainSpecApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            FirebaseApp.initializeApp(this)
        }
    }
}
