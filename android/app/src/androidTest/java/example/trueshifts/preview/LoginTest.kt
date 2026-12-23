package example.trueshifts.preview

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginTest {
    @Test fun signedOutLaunch() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val context = inst.targetContext
        val ui = UiDevice.getInstance(inst)
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        fun button(label: String) = checkNotNull(ui.wait(Until.findObject(By.desc(label)), 10000)) { label }
        val signIn = button("Sign in")
        check(!ui.hasObject(By.desc("Demo")))
        check(!ui.hasObject(By.text("Harbour Logistics")))
        signIn.click()
        check(ui.wait(Until.hasObject(By.text("Enter a valid email address.")), 4000))
        button("Forgot password?").click()
        button("Done").click()
        button("Sign in")
    }
}
