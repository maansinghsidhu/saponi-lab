package com.northfield.saponilab

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

class SaponiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                val appCheck = FirebaseAppCheck.getInstance()
                val factory =
                    if (BuildConfig.DEBUG) {
                        val cls = Class.forName(
                            "com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory",
                        )
                        cls.getMethod("getInstance").invoke(null) as AppCheckProviderFactory
                    } else {
                        PlayIntegrityAppCheckProviderFactory.getInstance()
                    }
                appCheck.installAppCheckProviderFactory(factory)
            }
        }
    }
}
