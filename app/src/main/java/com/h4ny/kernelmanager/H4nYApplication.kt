package com.h4ny.kernelmanager

import android.app.Application
import com.h4ny.kernelmanager.data.monitoring.SharedMonitoringController

class H4nYApplication : Application() {

    internal val monitoringController by lazy {
        SharedMonitoringController(this)
    }
}
