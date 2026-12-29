package com.typolock.app

import android.os.Looper
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Launch regression coverage: a successful APK build must not hide a startup crash. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LaunchSmokeTest {

    @Test
    fun splashActivityLaunchesWithoutCrash() {
        val controller = Robolectric.buildActivity(SplashActivity::class.java).setup()
        shadowOf(Looper.getMainLooper()).idle()

        assertNotNull(controller.get())
        controller.pause().stop().destroy()
    }

    @Test
    fun mainActivityLaunchesWithoutCrash() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        shadowOf(Looper.getMainLooper()).idle()

        assertNotNull(controller.get())
        controller.pause().stop().destroy()
    }
}
