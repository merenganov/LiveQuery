package com.example.livequery

import android.app.Application
import com.parse.Parse

class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()

        Parse.initialize(
            Parse.Configuration.Builder(this)
                .applicationId("Uop7ANcti84GDBOgYxtrvxGzgvrVEv8p5BLIrTjM")
                .clientKey("YlJQqmjwxiGKp5TFKQvnmeBknAUTRbYZ842ekoFP")
                .server("https://parseapi.back4app.com/")
                .build()
        )
    }
}
