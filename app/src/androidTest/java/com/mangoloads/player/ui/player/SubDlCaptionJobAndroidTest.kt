package com.mangoloads.player.ui.player

import android.Manifest
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.pm.PackageManager
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class SubDlCaptionJobAndroidTest {
    @Test fun jobRequiresNetworkBatteryAndAnUnexportedPlatformBindingWithNoPayload() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val job = SubDlCaptionJobs.specification(app)
        val service = app.packageManager.getServiceInfo(job.service, 0)
        assertEquals(SubDlCaptionJobService::class.java.name, service.name)
        assertFalse(service.exported)
        assertEquals("android.permission.BIND_JOB_SERVICE", service.permission)
        assertTrue(job.isRequireBatteryNotLow)
        assertEquals(JobInfo.NETWORK_TYPE_ANY, job.networkType)
        assertEquals(JobInfo.BACKOFF_POLICY_EXPONENTIAL, job.backoffPolicy)
        assertFalse(job.isPersisted)
        assertTrue(job.extras.isEmpty)
        assertEquals(PackageManager.PERMISSION_GRANTED, app.checkSelfPermission(Manifest.permission.ACCESS_NETWORK_STATE))
        assertEquals(PackageManager.PERMISSION_DENIED, app.checkSelfPermission(Manifest.permission.RECEIVE_BOOT_COMPLETED))
        assertEquals(PackageManager.PERMISSION_DENIED, app.checkSelfPermission(Manifest.permission.WAKE_LOCK))
        assertFalse(SubDlConnectivity(app).allowed(null))
    }

    @Test fun androidAcceptsTheBoundJobWithoutRunningAnyNetworkInTheFixture() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val scheduler = checkNotNull(app.getSystemService(JobScheduler::class.java))
        val fixtureId = 0x42534411
        val spec = SubDlCaptionJobs.specification(app, jobId = fixtureId, earliestMs = 3_600_000L)
        try {
            assertEquals(JobScheduler.RESULT_SUCCESS, scheduler.schedule(spec))
            val pending = checkNotNull(scheduler.getPendingJob(fixtureId))
            assertEquals(spec.service, pending.service)
            assertEquals(3_600_000L, pending.minLatencyMillis)
            assertTrue(pending.extras.isEmpty)
        } finally {
            scheduler.cancel(fixtureId)
        }
        assertNull(scheduler.getPendingJob(fixtureId))
    }

}
