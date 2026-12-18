package example.trueshifts.preview

import android.content.Intent
import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context = inst.targetContext
    private val device = UiDevice.getInstance(inst)
    private fun button(title: String) = checkNotNull(device.wait(Until.findObject(By.desc(title)), 10000)) { title }
    private fun text(title: String) = checkNotNull(device.wait(Until.findObject(By.text(title)), 6000)) { title }
    private fun capture(name: String) {
        device.waitForIdle()
        val image = inst.uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null), "Android-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }

    @Test fun profile() {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        button("My profile").click()
        button("5 stars · Excellent")
        capture("History")
        button("Raise a concern").click()
        val input = checkNotNull(device.wait(Until.findObject(By.clazz("android.widget.EditText")), 5000))
        button("5 stars · Excellent")
        capture("Concern")
        input.text = "Please check the shift."
        device.waitForIdle()
        if (!device.hasObject(By.desc("Submit demo concern"))) {
            device.swipe(320, device.displayHeight * 3 / 4, 320, device.displayHeight / 5, 35)
        }
        button("Submit demo concern").click()
        text("Concern submitted for review.")
        device.swipe(320, device.displayHeight * 2 / 3, 320, device.displayHeight / 2, 40)
        device.waitForIdle()
        text("Under review")
        text("Please check the shift.")
        capture("Pending")
        val decision = "The briefing was for a different shift. We’ve excluded this rating."
        for (i in 1..9) {
            val response = device.findObject(By.text(decision))
            if (response != null && response.visibleBounds.bottom < device.displayHeight * 9 / 10) break
            device.swipe(320, device.displayHeight * 3 / 4, 320, device.displayHeight / 2, 55)
            device.waitForIdle()
        }
        text(decision)
        text("Excluded from averages")
        capture("Excluded")
        button("Demo worker").click()
        button("Sam Patel").click()
        text("Checked every pallet before dispatch.")
        assertFalse(device.hasObject(By.text("Please check the shift.")))
        capture("Switch")
        button("Demo worker").click()
        button("Alex Chen").click()
        text("No ratings yet")
        capture("Empty")
        button("Demo worker").click()
        button("Sign out of demo").click()
        text("Signed out")
    }
}
