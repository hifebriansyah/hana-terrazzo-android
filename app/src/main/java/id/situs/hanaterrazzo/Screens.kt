package id.situs.hanaterrazzo

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay

val Page = Color(0xFFFEFEFE)
val Ink = Color(0xFF666666)
private val Line = Color(0xFFEEEEEE)
private val Green = Color(0xFFA2B29F)
val Dark = Color(0xFF404040)
private const val INTEREST = "Hana Terrazzo, Saya tertarik dengan produknya!"

@Composable
fun App(model: CatalogueViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    var in3D by rememberSaveable { mutableStateOf(false) }
    val grid = rememberLazyGridState()
    Box(Modifier.fillMaxSize().background(Page), Alignment.Center) {
        when (val s = state) {
            State.Loading -> Label("Loading…")
            State.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Label("The products could not be loaded. Check your connection.", align = TextAlign.Center, modifier = Modifier.padding(24.dp))
                Action("Try again", onClick = model::load)
            }
            is State.Ready -> {
                val item = s.catalogue.items.find { it.id == open }
                BackHandler(item != null) { if (in3D) in3D = false else open = null }
                when {
                    item == null -> Home(s.catalogue, grid) { open = it.id }
                    in3D -> ModelScreen(item) { in3D = false }
                    else -> Detail(item, { in3D = true }) { open = null }
                }
            }
        }
    }
}

@Composable
private fun Home(catalogue: Catalogue, grid: LazyGridState, onOpen: (Item) -> Unit) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            state = grid,
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            wide {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.logo), null, Modifier.padding(vertical = 20.dp).size(60.dp))
                    Label("Hana Terrazzo", size = 28.sp, weight = FontWeight.Medium)
                    Label(
                        "Discover the finest terrazzo furniture, meticulously crafted to transform your space into a heaven of luxury and style.",
                        align = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }
            wide { Slides(catalogue.slides.map { "$SITE/assets/images/s$it.webp" }) }
            items(catalogue.items.filter { it.main }, key = { "main${it.id}" }) { Picture(it, Modifier.clickable { onOpen(it) }) }

            heading("Featured Product", "The brand continually pushes the boundaries of design, experimenting with new textures, colors, and forms to meet the evolving tastes of its discerning clientele.")
            items(catalogue.items.filter { it.featured }, key = { "featured${it.id}" }) { Card(it, onOpen) }
            wide { Slides(catalogue.slides.map { "$SITE/assets/images/sw$it.webp" }) }

            heading("Product")
            items(catalogue.items, key = { it.id }) { Card(it, onOpen) }

            wide {
                Column(Modifier.padding(top = 24.dp, bottom = 90.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Rule()
                    Title("Visit Us")
                    Label("Ruko cosmo no 1, bedahan, sawangan, kota depok, 16519.", align = TextAlign.Center)
                    Label("© Hoki Hasil Bumi 2024. All Rights Reserved.", size = 12.sp, modifier = Modifier.padding(top = 24.dp))
                }
            }
        }
        Row(
            Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.navigationBars).padding(16.dp)
                .clip(CircleShape).background(Color(0xFF1FA855))
                .clickable(role = Role.Button) { context.openWhatsApp(INTEREST) }.padding(16.dp),
        ) { Icon(R.drawable.ic_message_circle, "WhatsApp", Color.White) }
    }
}

@Composable
private fun Detail(item: Item, onModel: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 600.dp).padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().height(64.dp)) {
                Box(Modifier.align(Alignment.CenterStart).clip(CircleShape).clickable(role = Role.Button, onClick = onBack).padding(12.dp)) {
                    Icon(R.drawable.ic_arrow_left, "Back")
                }
                Image(painterResource(R.drawable.logo), null, Modifier.align(Alignment.Center).size(40.dp))
            }
            Picture(item)
            Spacer(Modifier.height(12.dp))
            Action("View in 3D and in your room", R.drawable.ic_box, Modifier.fillMaxWidth(), onModel)

            Label(item.name, size = 28.sp, weight = FontWeight.Medium, modifier = Modifier.padding(top = 20.dp))
            Box(Modifier.padding(vertical = 10.dp).size(44.dp, 3.dp).background(Green, RoundedCornerShape(2.dp)))
            Label("By ${item.by}", weight = FontWeight.Bold)
            Label(item.description)
            Rule()
            Label(item.price, size = 20.sp, weight = FontWeight.Bold)
            Row(Modifier.padding(top = 4.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                Icon(R.drawable.ic_truck, null, size = 18)
                Label("Ready for delivery in ${item.timeRequired}")
            }
            Rule()
            Label("Specifications", weight = FontWeight.Bold)
            Label("•  Materials: ${item.material}")
            Label("•  General dimension (cm): ${item.dimensions}")
            Label("•  Weight (kg): ${item.weight}")
            Rule()
            Label("Available via", weight = FontWeight.Bold)
            Label("Tokopedia, Shopee and WhatsApp")
            Spacer(Modifier.height(12.dp))
            Action("Ask on WhatsApp", R.drawable.ic_message_circle, Modifier.fillMaxWidth()) {
                context.openWhatsApp("$INTEREST ${item.name} (${item.sku})")
            }
            Rule()
            Label("Shipping Policies", weight = FontWeight.Bold)
            Label("Please note that the cost of delivery is not included in the product price and may vary based on your delivery address.")
            Rule()
            Label("SKU: ${item.sku}", size = 12.sp, modifier = Modifier.padding(bottom = 24.dp))
        }
    }
}

// ---------- parts ----------

private fun LazyGridScope.wide(content: @Composable () -> Unit) = item(span = { GridItemSpan(maxLineSpan) }) { content() }

private fun LazyGridScope.heading(title: String, text: String? = null) = wide {
    Column(Modifier.padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Title(title)
        if (text != null) Label(text, align = TextAlign.Center)
    }
}

@Composable
private fun Title(text: String) = Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Label(text, size = 22.sp, weight = FontWeight.Medium)
    Box(Modifier.padding(top = 10.dp).size(50.dp, 3.dp).background(Green, RoundedCornerShape(2.dp)))
}

/** Pictures that change by themselves every five seconds, or with a swipe. */
@Composable
private fun Slides(pictures: List<String>) {
    if (pictures.isEmpty()) return
    val pager = rememberPagerState { pictures.size }
    LaunchedEffect(pager.settledPage) {
        delay(5_000)
        pager.animateScrollToPage((pager.settledPage + 1) % pictures.size)
    }
    Box {
        HorizontalPager(pager, Modifier.fillMaxWidth().aspectRatio(1.2f)) {
            AsyncImage(pictures[it], null, Modifier.fillMaxSize().background(Line), contentScale = ContentScale.Crop)
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(12.dp), Arrangement.spacedBy(8.dp)) {
            repeat(pictures.size) {
                Box(Modifier.size(9.dp).background(Color.White.copy(alpha = if (it == pager.currentPage) 1f else .5f), CircleShape))
            }
        }
    }
}

@Composable
private fun Picture(item: Item, modifier: Modifier = Modifier) =
    AsyncImage(item.picture, item.name, modifier.fillMaxWidth().aspectRatio(1f).background(Line), contentScale = ContentScale.Crop)

@Composable
private fun Card(item: Item, onOpen: (Item) -> Unit) = Column(Modifier.clickable { onOpen(item) }) {
    Picture(item)
    Label(item.name, modifier = Modifier.padding(top = 8.dp))
    Label(item.price, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun Rule() = Box(Modifier.padding(vertical = 16.dp).fillMaxWidth().height(1.dp).background(Line))

@Composable
fun Action(text: String, @DrawableRes icon: Int? = null, modifier: Modifier = Modifier, onClick: () -> Unit) = Row(
    modifier.clip(RoundedCornerShape(8.dp)).background(Dark).clickable(role = Role.Button, onClick = onClick).padding(16.dp, 14.dp),
    Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
) {
    if (icon != null) Icon(icon, null, Color.White, 20)
    Label(text, color = Color.White, weight = FontWeight.Medium)
}

@Composable
fun Icon(@DrawableRes id: Int, name: String?, color: Color = Ink, size: Int = 24) =
    Image(painterResource(id), name, Modifier.size(size.dp), colorFilter = ColorFilter.tint(color))

@Composable
fun Label(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 15.sp,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Ink,
    align: TextAlign = TextAlign.Start,
) = BasicText(text, modifier, TextStyle(color = color, fontSize = size, fontWeight = weight, textAlign = align, lineHeight = size * 1.45f))
