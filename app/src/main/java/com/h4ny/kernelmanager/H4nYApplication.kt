package com.h4ny.kernelmanager

import android.app.Application
import com.h4ny.kernelmanager.data.profiles.CpuProfileEngine
import com.h4ny.kernelmanager.data.profiles.FileCpuProfileRecoveryStore
import com.h4ny.kernelmanager.data.profiles.RootCpuProfileBackend
import com.h4ny.kernelmanager.data.monitoring.SharedMonitoringController

class H4nYApplication : Application() {

    internal val cpuProfileEngine by lazy {
        CpuProfileEngine(RootCpuProfileBackend(), FileCpuProfileRecoveryStore(this))
    }

    internal val monitoringController by lazy {
        SharedMonitoringController(this)
    }
}
