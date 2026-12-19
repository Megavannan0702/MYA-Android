package com.mya.attendance

import android.app.Application
import com.mya.attendance.worker.AttendanceReminderWorker

class MyaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AttendanceReminderWorker.createChannel(this)
        AttendanceReminderWorker.scheduleDaily(this)
    }
}
