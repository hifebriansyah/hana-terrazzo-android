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

private fun Context.open(address: Uri) = try {
    startActivity(Intent(Intent.ACTION_VIEW, address))
} catch (_: ActivityNotFoundException) {
    // no browser on the phone: nothing to open it with
}

fun Context.openWhatsApp(text: String) {
    open("https://api.whatsapp.com/send".toUri().buildUpon()
        .appendQueryParameter("phone", "628989090112").appendQueryParameter("text", text).build())
}
