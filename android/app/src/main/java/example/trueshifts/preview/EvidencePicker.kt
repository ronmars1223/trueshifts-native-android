package example.trueshifts.preview

import android.app.Activity
import android.content.Intent
import android.util.Base64
import com.facebook.react.bridge.*
import java.io.ByteArrayOutputStream

// Read only the selected document. No storage permission or persistent URI grants.
class EvidencePicker(private val context: ReactApplicationContext) : ReactContextBaseJavaModule(context) {
    override fun getName() = "EvidencePicker"
    private var pending: Promise? = null
    private val listener = object : BaseActivityEventListener() {
        override fun onActivityResult(activity: Activity, requestCode: Int, resultCode: Int, data: Intent?) {
            if (requestCode != 8508) return
            val promise = pending ?: return
            pending = null
            val uri = data?.data
            if (resultCode != Activity.RESULT_OK || uri == null) { promise.resolve(null); return }
            Thread {
                try {
                    require(uri.scheme == "content")
                    val out = ByteArrayOutputStream()
                    context.contentResolver.openInputStream(uri)!!.use { input ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            require(out.size() + count <= 5242880)
                            out.write(buffer, 0, count)
                        }
                    }
                    promise.resolve(Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP))
                } catch (_: Exception) { promise.reject("file", "Unable to read attachment") }
            }.start()
        }
    }
    init { context.addActivityEventListener(listener) }
    @ReactMethod fun pick(p: Promise) {
        UiThreadUtil.runOnUiThread {
            val activity = context.currentActivity
            if (activity == null || pending != null) { p.reject("busy", "Picker unavailable"); return@runOnUiThread }
            pending = p
            val request = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/jpeg","image/png","application/pdf"))
            }
            try { activity.startActivityForResult(request,8508) }
            catch (_: Exception) { pending = null; p.reject("file", "Picker unavailable") }
        }
    }
    override fun invalidate() {
        context.removeActivityEventListener(listener)
        pending = null
        super.invalidate()
    }
}
