package example.trueshifts.preview

import android.content.Intent
import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InboxTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context = inst.targetContext
    private val ui = UiDevice.getInstance(inst)
    private val mid get() = ui.displayWidth / 2
    private val height get() = ui.displayHeight
    private fun tap(name: String) {
        for (attempt in 0..3) {
            val control = ui.wait(Until.findObject(By.desc(name)), 2000)
            if (control != null && control.visibleBounds.height() > 40 && control.isEnabled) {
                control.click()
                ui.waitForIdle()
                return
            }
            ui.swipe(mid, height * 3 / 4, mid, height / 3, 40)
        }
        error(name)
    }
    private fun text(name: String) {
        check(ui.wait(Until.hasObject(By.text(name)), 7000)) { name }
    }
    private fun capture(name: String) {
        ui.waitForIdle()
        val image = inst.uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null), "Android-Inbox-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
    private fun send(body: String) {
        val input = checkNotNull(ui.wait(Until.findObject(By.clazz("android.widget.EditText")), 6500))
        input.text = body
        ui.waitForIdle()
        tap("Send")
    }

    @Test fun inbox() {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        val job = "Job 2701 · Harbour Logistics"
        text("Harbour Logistics")
        tap("Inbox")
        capture("Notices")
        tap("Open Site briefing")
        tap("Acknowledge announcement")
        text("Acknowledged")
        capture("Acknowledged")
        tap("Back")
        tap("Chats")
        tap("Start job chat")
        tap(job + " · 2 crew")
        send("Meet at dispatch")
        tap("Demo worker")
        tap("Sam Patel")
        tap("Chats")
        capture("Unread")
        tap(job)
        text("Meet at dispatch")
        send("On my way")
        tap(job)
        tap("Demo worker")
        tap("Agency reply")
        text("Thanks, your message reached the agency.")
        capture("Crew")
        tap("Demo worker")
        tap("Alex Chen")
        tap("Chats")
        tap("Start job chat")
        text("No eligible jobs. At least two confirmed crew members are required.")
        capture("Unassigned")
        tap("Demo worker")
        tap("Replace Sam with Alex")
        tap(job + " · 2 crew")
        check(!ui.hasObject(By.text("Meet at dispatch")))
        capture("Replacement")
        tap("Alerts")
        text("Private alerts")
        capture("Alerts")
    }
}
