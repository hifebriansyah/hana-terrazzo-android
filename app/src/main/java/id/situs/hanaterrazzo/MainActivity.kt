package id.situs.hanaterrazzo

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

private fun Context.open(address: Uri, app: String? = null) = try {
    startActivity(Intent(Intent.ACTION_VIEW, address).setPackage(app))
    true
} catch (_: ActivityNotFoundException) {
    false
}

fun Context.openWhatsApp(text: String) {
    open("https://api.whatsapp.com/send".toUri().buildUpon()
        .appendQueryParameter("phone", "628989090112").appendQueryParameter("text", text).build())
}

/** Google's Scene Viewer shows the model in 3D, and in the room on a phone that can do AR. */
fun Context.openModel(item: Item) {
    val viewer = "https://arvr.google.com/scene-viewer/1.0".toUri().buildUpon()
        .appendQueryParameter("file", item.model)
        .appendQueryParameter("mode", "ar_preferred")
        .appendQueryParameter("title", item.name)
        .build()
    // a phone without the Google app gets the website, which has a 3D view too
    if (!open(viewer, "com.google.android.googlequicksearchbox")) open(item.page.toUri())
}
