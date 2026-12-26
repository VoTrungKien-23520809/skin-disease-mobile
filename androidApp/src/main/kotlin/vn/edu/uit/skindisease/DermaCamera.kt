package vn.edu.uit.skindisease

import android.content.Context
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import vn.edu.uit.skindisease.ui.SkinTheme

@Composable
internal fun DermaCamera(
    owner: LifecycleOwner,
    onExit: () -> Unit,
    onGallery: () -> Unit,
    onCaptured: (File) -> Unit,
    onError: () -> Unit,
) {
    val context = LocalContext.current
    val controller = remember(context) {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            imageCaptureMode = ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        }
    }
    var ready by remember { mutableStateOf(false) }
    var shooting by remember { mutableStateOf(false) }
    var front by remember { mutableStateOf(false) }
    var canSwitch by remember { mutableStateOf(false) }
    var canFlash by remember { mutableStateOf(false) }
    var flash by remember { mutableStateOf(false) }
    val active = remember { java.util.concurrent.atomic.AtomicBoolean(true) }
    val exit = { if (!shooting) onExit() }
    BackHandler { exit() }
    DisposableEffect(controller, owner) {
        active.set(true)
        val future = controller.initializationFuture
        future.addListener({
            if (active.get()) {
                try {
                    future.get()
                    val rear = controller.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                    val selfie = controller.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                    check(rear || selfie)
                    canSwitch = rear && selfie
                    front = !rear
                    if (front) controller.cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                    controller.bindToLifecycle(owner)
                    canFlash = controller.cameraInfo?.hasFlashUnit() == true
                    ready = true
                } catch (error: Exception) {
                    Log.w("Derma", "Camera unavailable", error)
                    onError()
                }
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose { active.set(false); controller.unbind() }
    }
    SkinTheme(dark = true) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = exit, enabled = !shooting) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Quay lại")
                    }
                    Text("Chụp ảnh", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        flash = !flash
                        controller.imageCaptureFlashMode = if (flash) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
                    }, enabled = canFlash && !shooting) {
                        Icon(if (flash) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff, "Đèn flash")
                    }
                }
                Box(Modifier.fillMaxWidth().weight(1f).background(Color.Black), contentAlignment = Alignment.Center) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                this.controller = controller
                            }
                        },
                        onRelease = { it.controller = null },
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (!ready || shooting) CircularProgressIndicator() else FocusGuides()
                }
                Text("Đặt vùng da vào giữa khung", Modifier.padding(top = 18.dp, bottom = 12.dp),
                    style = MaterialTheme.typography.bodyLarge)
                Row(Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onGallery, enabled = !shooting) {
                        Icon(Icons.Outlined.PhotoLibrary, "Chọn từ thư viện", Modifier.size(28.dp))
                    }
                    val shrink = animateFloatAsState(if (shooting) .85f else 1f, tween(140), label = "Màn trập")
                    IconButton(onClick = {
                        shooting = true
                        capture(context, controller,
                            onSaved = { if (active.get()) onCaptured(it) else it.delete() },
                            onError = { if (active.get()) { shooting = false; onError() } })
                    }, enabled = ready && !shooting, modifier = Modifier.size(80.dp)
                        .graphicsLayer { scaleX = shrink.value; scaleY = scaleX }
                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .semantics { contentDescription = "Chụp ảnh ngay" }) {
                        Box(Modifier.size(66.dp).background(Color.White, CircleShape))
                    }
                    val turn = animateFloatAsState(if (front) 180f else 0f, tween(360), label = "Đổi ống kính")
                    IconButton(onClick = {
                        try {
                            front = !front
                            flash = false
                            controller.imageCaptureFlashMode = ImageCapture.FLASH_MODE_OFF
                            controller.cameraSelector = if (front) CameraSelector.DEFAULT_FRONT_CAMERA
                                else CameraSelector.DEFAULT_BACK_CAMERA
                            canFlash = controller.cameraInfo?.hasFlashUnit() == true
                        } catch (_: IllegalStateException) { onError() }
                    }, enabled = canSwitch && !shooting) {
                        Icon(Icons.Outlined.Cameraswitch, "Đổi camera",
                            Modifier.size(30.dp).graphicsLayer { rotationZ = turn.value })
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusGuides() {
    Canvas(Modifier.fillMaxSize()) {
        val arm = 26.dp.toPx()
        val white = Color.White.copy(alpha = .92f)
        val inset = size.minDimension * .42f
        for (dx in listOf(-1f, 1f)) for (dy in listOf(-1f, 1f)) {
            val p = center + Offset(inset * dx, inset * dy)
            drawLine(white, p, p - Offset(arm * dx, 0f), 3.dp.toPx(), StrokeCap.Round)
            drawLine(white, p, p - Offset(0f, arm * dy), 3.dp.toPx(), StrokeCap.Round)
        }
        val r = 9.dp.toPx()
        drawLine(white, center - Offset(r, 0f), center + Offset(r, 0f), 2.dp.toPx())
        drawLine(white, center - Offset(0f, r), center + Offset(0f, r), 2.dp.toPx())
    }
}

private fun capture(context: Context, controller: LifecycleCameraController,
                    onSaved: (File) -> Unit, onError: () -> Unit) {
    val file = try {
        File.createTempFile("skin_", ".jpg", File(context.cacheDir, "captured").apply { mkdirs() })
    } catch (_: java.io.IOException) { onError(); return }
    try {
        controller.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(),
            ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) = onSaved(file)
                override fun onError(exception: ImageCaptureException) { file.delete(); onError() }
            })
    } catch (_: IllegalStateException) { file.delete(); onError() }
}
