package id.situs.hanaterrazzo

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** The website: the products, the pictures and the 3D models all come from here. */
const val SITE = "https://hana.situs.id"

data class Item(
    val id: Int,
    val name: String,
    val description: String,
    val price: String,
    val dimensions: String,
    val weight: String,
    val by: String,
    val timeRequired: String,
    val sku: String,
    val material: String,
    val featured: Boolean,
    val main: Boolean,
) {
    val picture get() = "$SITE/assets/images/$id.webp"
    val model get() = "$SITE/assets/3d/$id.glb"
}

data class Catalogue(val items: List<Item>, val slides: List<Int>)

fun parse(items: String, slides: String) = Catalogue(
    items = JSONArray(items).let { list ->
        List(list.length()) {
            val o = list.getJSONObject(it)
            Item(
                id = o.getInt("id"),
                name = o.getString("name"),
                description = o.optString("description"),
                price = o.optString("price"),
                dimensions = o.optString("dimensions"),
                weight = o.optString("weight"),
                by = o.optString("by"),
                timeRequired = o.optString("timeRequired"),
                sku = o.optString("sku"),
                material = o.optString("material"),
                featured = o.optBoolean("featured"),
                main = o.optBoolean("main"),
            )
        }
    },
    slides = JSONArray(slides).let { list -> List(list.length()) { list.getJSONObject(it).getInt("id") } },
)

sealed interface State {
    data object Loading : State
    data object Failed : State
    data class Ready(val catalogue: Catalogue) : State
}

class CatalogueViewModel(app: Application) : AndroidViewModel(app) {
    private val current = MutableStateFlow<State>(State.Loading)
    val state = current.asStateFlow()

    init {
        load()
    }

    /** Shows the copy on the phone at once, then the one of the site. */
    fun load() {
        viewModelScope.launch {
            if (current.value !is State.Ready) {
                current.value = saved()?.let { State.Ready(it) } ?: State.Loading
            }
            try {
                current.value = State.Ready(download())
            } catch (_: Exception) {
                if (current.value !is State.Ready) current.value = State.Failed
            }
        }
    }

    private fun file(name: String) = File(getApplication<Application>().filesDir, name)

    private suspend fun saved() = withContext(Dispatchers.IO) {
        runCatching { parse(file("items.json").readText(), file("slides.json").readText()) }.getOrNull()
    }

    private suspend fun download() = withContext(Dispatchers.IO) {
        val items = get("$SITE/data/items.json")
        val slides = get("$SITE/data/slides.json")
        parse(items, slides).also { // only a good answer is kept
            file("items.json").writeText(items)
            file("slides.json").writeText(slides)
        }
    }

    private fun get(address: String) = fetch(address).decodeToString()
}

/** The 3D model as a file on the phone: the newest one, or without a connection the one from last time. */
suspend fun modelFile(context: Context, item: Item): File? = withContext(Dispatchers.IO) {
    val file = File(context.cacheDir, "${item.id}.glb")
    try {
        val part = File(context.cacheDir, "${item.id}.part")
        part.writeBytes(fetch(item.model))
        part.renameTo(file)
    } catch (_: IOException) {
        // the old file, if there is one
    }
    file.takeIf { it.exists() }
}

private fun fetch(address: String): ByteArray {
    val connection = URL(address).openConnection() as HttpURLConnection
    connection.connectTimeout = 15_000
    connection.readTimeout = 15_000
    try {
        if (connection.responseCode != 200) throw IOException("HTTP ${connection.responseCode}")
        return connection.inputStream.readBytes()
    } finally {
        connection.disconnect()
    }
}
