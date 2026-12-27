package id.situs.hanaterrazzo

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.ar.core.Anchor
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.HitResult
import com.google.ar.core.Session
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.PlacementReticleVisual
import io.github.sceneview.ar.ReticlePhase
import io.github.sceneview.ar.arcore.rememberDetectedPlanes
import io.github.sceneview.ar.placementHit
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** A product in 3D, and in the room on a phone that Google's AR service supports. */
@Composable
fun ModelScreen(item: Item, onBack: () -> Unit) {
    val context = LocalContext.current
    var attempt by remember { mutableIntStateOf(0) }
    var file by remember { mutableStateOf<Uri?>(null) }
    var failed by remember { mutableStateOf(false) }
    var hasAr by remember { mutableStateOf(false) }
    var room by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(attempt) {
        failed = false
        file = modelFile(context, item)?.let(Uri::fromFile)
        failed = file == null
    }
    LaunchedEffect(Unit) {
        val service = ArCoreApk.getInstance()
        var answer = service.checkAvailability(context)
        while (answer.isTransient) { // it asks Google the first time
            delay(200)
            answer = service.checkAvailability(context)
        }
        hasAr = answer.isSupported
    }

    Box(Modifier.fillMaxSize().background(Page), Alignment.Center) {
        val model = file
        when {
            failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Label("The 3D model could not be loaded. Check your connection.", align = TextAlign.Center, modifier = Modifier.padding(24.dp))
                Action("Try again") { attempt++ }
            }
            model == null -> Label("Loading…")
            room && hasAr -> Room(model.toString())
            else -> Turntable(model.toString())
        }
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
            Box(Modifier.clip(CircleShape).background(Page.copy(alpha = .8f)).clickable(role = Role.Button, onClick = onBack).padding(12.dp)) {
                Icon(R.drawable.ic_arrow_left, "Back")
            }
            if (hasAr && !failed) Row(
                Modifier.align(Alignment.BottomCenter).clip(CircleShape).background(Dark).padding(4.dp), Arrangement.spacedBy(4.dp),
            ) {
                Mode("3D", !room) { room = false }
                Mode("In your room", room) { room = true }
            }
        }
    }
}

@Composable
private fun Mode(text: String, on: Boolean, onClick: () -> Unit) = Label(
    text,
    Modifier.clip(CircleShape).background(if (on) Page else Dark).clickable(role = Role.Tab, onClick = onClick)
        .semantics { selected = on }.padding(horizontal = 18.dp, vertical = 10.dp),
    color = if (on) Ink else Color.White,
    weight = FontWeight.Medium,
)

/** The longest side of the product is 1 in [Turntable]. From here it fits in the screen, also in a narrow one. */
@Composable
private fun Turntable(model: String) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val distance = 1.9f / min(1f, maxWidth / maxHeight)
    key(distance) { Turntable(model, distance) } // all new when the phone is turned: a removed view also destroys its model
}

/** One finger turns the product, two fingers make it bigger. */
@Composable
private fun Turntable(model: String, distance: Float) {
    val engine = rememberEngine()
    val loader = rememberModelLoader(engine)
    val instance = rememberModelInstance(loader, fileLocation = model)
    val eye = Position(-.546f * distance, .309f * distance, .779f * distance) // the angle of the website
    SceneView(
        Modifier.fillMaxSize(),
        surfaceType = SurfaceType.TextureSurface, // the only type that can be see-through
        engine = engine,
        modelLoader = loader,
        isOpaque = false, // the page is the background
        cameraNode = rememberCameraNode(engine) {
            position = eye
            lookAt(Position())
        },
        cameraManipulator = rememberCameraManipulator(orbitHomePosition = eye, targetPosition = Position()),
    ) {
        instance?.let { ModelNode(it, scaleToUnits = 1f, centerOrigin = Position()) }
    }
    if (instance == null) Box(Modifier.fillMaxSize(), Alignment.Center) { Label("Loading…") }
}

/** Asks for the camera first. */
@Composable
private fun Room(model: String) {
    val context = LocalContext.current
    var allowed by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }
    LaunchedEffect(Unit) { if (!allowed) ask.launch(Manifest.permission.CAMERA) }
    if (allowed) Camera(model) else Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Label("To show the product in your room, the app needs the camera. The picture stays on your phone.", align = TextAlign.Center, modifier = Modifier.padding(24.dp))
        Action("Allow the camera") { ask.launch(Manifest.permission.CAMERA) }
    }
}

/**
 * A tap puts the product on the floor or a table, in its real size. The place of the first tap stays the anchor;
 * later the product only moves relative to it ([spot], in metres). The fingers are in [Hands].
 */
@Composable
private fun Camera(model: String) {
    val engine = rememberEngine()
    val loader = rememberModelLoader(engine)
    val materials = rememberMaterialLoader(engine)
    var session by remember { mutableStateOf<Session?>(null) }
    val frame = remember { AtomicReference<Frame?>() } // only read when a finger does something
    var screen by remember { mutableStateOf(IntSize.Zero) }
    var anchor by remember { mutableStateOf<Anchor?>(null) }
    var spot by remember { mutableStateOf(Position()) }
    var ready by remember { mutableStateOf(false) } // the ring found a floor

    /** The place on the floor under this point of the screen. */
    fun floor(at: Offset): HitResult? = frame.get()?.let { placementHit(it, it.hitTest(at.x, at.y), instantPlacement = false) }
    fun Anchor.local(hit: HitResult) = pose.inverse().compose(hit.hitPose).let { Position(it.tx(), it.ty(), it.tz()) }

    val density = LocalDensity.current.density
    val buzz = LocalHapticFeedback.current
    val hands = remember(density) {
        var start = Position() // where the product was when the drag began
        Hands(
            density,
            onTap = { at ->
                val place = anchor
                if (place != null) floor(at)?.let { spot = place.local(it) }
                else (floor(at) ?: floor(Offset(screen.width / 2f, screen.height / 2f)))?.let { anchor = it.createAnchor() }
            },
            onDrag = { first, to, begins ->
                if (begins) start = spot
                val place = anchor
                val a = floor(first)?.let { place?.local(it) }
                val b = floor(to)?.let { place?.local(it) }
                if (a != null && b != null) spot = Position(start.x + b.x - a.x, start.y + b.y - a.y, start.z + b.z - a.z)
            },
            onReset = { buzz.performHapticFeedback(HapticFeedbackType.LongPress) },
        )
    }

    ARSceneView(
        Modifier.fillMaxSize().onSizeChanged { screen = it },
        engine = engine,
        modelLoader = loader,
        materialLoader = materials,
        // ARCore's own choice. The library takes the highest resolution, and with that ARCore crashed on a Redmi Note 14.
        sessionCameraConfig = null,
        planeFindingMode = Config.PlaneFindingMode.HORIZONTAL,
        planeRenderer = anchor == null, // the dots on the floor, until the product stands there
        onSessionUpdated = { now, newest ->
            if (session !== now) session = now
            frame.set(newest)
            hands.tick(SystemClock.uptimeMillis())
        },
        onTouchEvent = { event, hit ->
            val gone = if (event.actionMasked == MotionEvent.ACTION_POINTER_UP) event.actionIndex else -1
            val fingers = (0 until event.pointerCount).filter { it != gone }.map { Offset(event.getX(it), event.getY(it)) }
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> hands.down(
                    fingers[0], generateSequence(hit?.nodeOrNull) { it.parent }.any { it is ModelNode }, event.eventTime,
                )
                MotionEvent.ACTION_UP -> hands.up()
                MotionEvent.ACTION_CANCEL -> hands.cancel()
                else -> hands.move(fingers)
            }
            true
        },
    ) {
        val place = anchor
        if (place == null) {
            if (screen != IntSize.Zero) PlacementReticle(screen.width / 2f, screen.height / 2f, onHitResultChanged = { ready = it != null }) {
                PlacementReticleVisual(materials, if (ready) ReticlePhase.READY else ReticlePhase.SEARCHING)
            }
        } else {
            val planes by rememberDetectedPlanes(session)
            planes.forEach { key(it) { ShadowReceiverPlane(plane = it) } }
            AnchorNode(place) {
                Node(position = spot, rotation = Rotation(y = hands.yaw), scale = Scale(hands.size)) {
                    rememberModelInstance(loader, fileLocation = model)?.let {
                        ModelNode(it, centerOrigin = Position(y = -1f)) // it stands on its lowest point
                    }
                }
            }
        }
    }

    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 72.dp, vertical = 16.dp), Alignment.TopCenter) {
        val pill = Modifier.clip(CircleShape).background(Dark.copy(alpha = .8f))
        if (anchor == null) Label(
            if (ready) "Tap to put it here." else "Move your phone slowly over the floor.",
            pill.padding(horizontal = 18.dp, vertical = 10.dp), color = Color.White, align = TextAlign.Center,
        ) else Row(
            pill.clickable(enabled = hands.size != 1f, onClickLabel = "Real size", role = Role.Button, onClick = hands::realSize)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
        ) {
            Icon(R.drawable.ic_ruler, null, Color.White, 18)
            Label(if (hands.size == 1f) "Real size" else "${(hands.size * 100).roundToInt()}%  ·  Back to real size", color = Color.White)
        }
    }
}
