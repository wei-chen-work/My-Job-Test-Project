package com.wayne.jobTest

import android.app.Application
import com.wayne.common.log.Logger
import com.wayne.common.notify.NotificationHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class JobTestApplication : Application(){

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onCreate() {
        super.onCreate()
        Logger.init(BuildConfig.DEBUG)

        notificationHelper.createNotificationChannel()
    }
}