package eu.demo.abrastore.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the startup Baseline Profile.
 *
 * Run: `./gradlew :app:generateReleaseBaselineProfile` with a connected device / emulator (API 28+).
 * The journey covers cold start up to the first frame of the login screen (the app requires
 * credentials, so deeper journeys are intentionally not automated).
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(
        packageName = TARGET_PACKAGE,
        includeInStartupProfile = true,
    ) {
        pressHome()
        startActivityAndWait()
    }

    private companion object {
        const val TARGET_PACKAGE = "eu.demo.abrastore"
    }
}
