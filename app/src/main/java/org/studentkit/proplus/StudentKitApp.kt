package org.studentkit.proplus

import android.app.Application
import org.studentkit.proplus.data.cache.BoundedBitmapCache
import org.studentkit.proplus.data.repository.StudentKitRepository

class StudentKitApp : Application() {

    lateinit var repository: StudentKitRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = StudentKitRepository(applicationContext)
        repository.initializeAsync()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        BoundedBitmapCache.onTrimMemory(level)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        BoundedBitmapCache.evictAll()
    }
}
