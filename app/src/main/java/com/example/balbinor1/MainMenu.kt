@file:OptIn(androidx.camera.core.ExperimentalGetImage::class)

package com.example.balbinor1
import android.media.AudioManager
import android.media.ToneGenerator

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator // ✅ OVERLAY (IMPORT NUEVO)
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

// Fuentes definidas A MANO en este archivo (res/font/lito.ttf y res/font/litty.ttf)
private val LitoFontFamily = FontFamily(
    Font(resId = R.font.lit8, weight = FontWeight.Bold)
)

private val LEDFontFamily = FontFamily(
    Font(resId = R.font.lit11, weight = FontWeight.Bold)
)

private val LittyFontFamily = FontFamily(
    Font(resId = R.font.lit111, weight = FontWeight.Normal)
)

// Colores pedidos
private val ScreenBg = Color(0xFF3E97B9)   // #3E97B9
private val AquaGreen = Color(0xFF00FFB3)  // verde agua
private val BorderWhite = Color.White

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainMenu(
    clientesPendientes: Int,
    onComenzar: () -> Unit,
    panelResId: Int = R.drawable.menu_panel // <- Cambiá a R.drawable.menu_panel cuando agregues menu_panel.png
) {
    // Borde del lector: blanco por defecto, verde si detecta QR (Quick Response)
    var lastQrDetectedAt by remember { mutableStateOf(0L) }
    var nowTick by remember { mutableStateOf(SystemClock.elapsedRealtime()) }

    // ✅ BEEP: estado + generador de tono (pitido) con cooldown
    var lastBeepAt by remember { mutableStateOf(0L) } // ✅ BEEP
    val toneGen = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) } // ✅ BEEP
    DisposableEffect(Unit) { // ✅ BEEP
        onDispose { toneGen.release() }
    }

    // ✅ OVERLAY (ESTADO NUEVO)
    var showLoadingOverlay by remember { mutableStateOf(false) }

    // ✅ OVERLAY (1.5s y luego redirige)
    LaunchedEffect(showLoadingOverlay) {
        if (showLoadingOverlay) {
            delay(1500)
            onComenzar()
            showLoadingOverlay = false
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowTick = SystemClock.elapsedRealtime()
            delay(150)
        }
    }

    val qrDetectedRecently = lastQrDetectedAt != 0L && (nowTick - lastQrDetectedAt) <= 900L
    val qrBorderColor = if (qrDetectedRecently) AquaGreen else BorderWhite

    // ✅ OVERLAY: envolvemos tu Column en un Box para poder dibujar el overlay encima
    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBg)
                .statusBarsPadding()
                .padding(top = 16.dp, bottom = 7.dp)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Top
        ) {
            // ✅ SEDE: pill negra + bullet redondo + texto blanco
            SedePill(
                text = "SEDE NUMERO 008",
                modifier = Modifier.padding(start = 4.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Título
            Text(
                text = "Hola, ALFREDO! Bienvenido",
                fontFamily = LittyFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 55.sp,
                lineHeight = 57.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Marquee animado
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .height(44.dp)
                    .background(Color(0xFF656469), RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "CLIENTES PENDIENTES: $clientesPendientes",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .basicMarquee(),
                    maxLines = 1,
                    fontFamily = LEDFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 36.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // === REEMPLAZO DEL BLOQUE 2x2 POR PNG DEL MISMO TAMAÑO ===
            MenuPanelImage(
                resId = panelResId,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            // Empuja el lector + botón hacia abajo


            // === LECTOR QR (BORDE BLANCO / VERDE AL DETECTAR) ===
            QrScannerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .height(260.dp),
                borderColor = qrBorderColor,
                onQrDetected = {
                    val t = SystemClock.elapsedRealtime()
                    lastQrDetectedAt = t

                    // ✅ BEEP: suena al detectar (cuando se pone verde), máx 1 vez cada 1200ms
                    if (t - lastBeepAt > 1200L) {
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
                        lastBeepAt = t
                    }
                }
            )

            Spacer(modifier = Modifier.height(1.dp))

            // ✅ BOTÓN ROJO SIN BORDE
            // ✅ TEXTO con doble borde: blanco grueso + negro 1px por fuera
            Button(
                // ✅ OVERLAY: en vez de navegar directo, activamos overlay
                onClick = { showLoadingOverlay = true },
                enabled = !showLoadingOverlay, // ✅ OVERLAY: evita doble click mientras carga
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    // ✅ BOTON MAS PEGADO: antes era .padding(vertical = 34.dp)
                    .padding(top = 10.dp, bottom = 0.dp)
                    .height(64.dp),
                shape = RoundedCornerShape(33.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDB4F30),
                    contentColor = Color.White
                )
            ) {
                DoubleOutlinedText(
                    modifier = Modifier.fillMaxSize(),
                    text = "Escanear QR",
                    fontFamily = LittyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    fillColor = Color.White,
                    innerStrokeColor = Color.White, // borde blanco grueso
                    innerStrokePx = 6f,             // grosor blanco (px)
                    outerStrokeColor = Color.Black, // borde negro por fuera
                    outerStrokePx = 1f,             // 1px negro
                    textAlign = TextAlign.Center
                )
            }
        }

        // ✅ OVERLAY: blanco full + carga circular + texto
        if (showLoadingOverlay) {
            LoadingQrOverlay(
                modifier = Modifier.fillMaxSize(),
                text = "Cargando QR"
            )
        }
    }
}

@Composable
private fun LoadingQrOverlay(
    modifier: Modifier = Modifier,
    text: String
) {
    Box(
        modifier = modifier.background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                strokeWidth = 6.dp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = text,
                fontFamily = LitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.Black
            )
        }
    }
}

@Composable
private fun SedePill(
    text: String,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .background(Color.Black, pillShape)
            .clip(pillShape)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bullet redondo
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(Color.White, CircleShape)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = text,
                fontFamily = LitoFontFamily,
                fontSize = 18.sp,
                color = Color.White
            )
        }
    }
}

/**
 * PNG que ocupa EXACTAMENTE el alto del bloque 2x2 original:
 * square = (ancho - 12dp) / 2
 * alto = (2*square) + 12dp
 */
@Composable
private fun MenuPanelImage(
    resId: Int,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val square = (maxWidth - 12.dp) / 2
        val totalHeight = (square * 1) + 1.dp

        Image(
            painter = painterResource(id = resId),
            contentDescription = "panel",
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun QrScannerBox(
    modifier: Modifier = Modifier,
    borderColor: Color,
    onQrDetected: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .border(width = 3.dp, color = borderColor, shape = shape)
            .background(Color.Black.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        if (!hasCameraPermission) {
            Text(
                text = "Necesito permiso de cámara para leer el QR",
                color = Color.White,
                fontFamily = LittyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            CameraPreviewWithQrAnalyzer(
                onAnyQrDetected = onQrDetected,
                lifecycleOwner = lifecycleOwner
            )
        }
    }
}

private class AnyQrAnalyzer(
    private val onAnyQrDetected: () -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()
    private val lastValue = AtomicReference<String?>(null)

    @androidx.camera.core.ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                val value = barcodes.firstOrNull()?.rawValue
                if (!value.isNullOrBlank()) {
                    if (lastValue.get() != value) lastValue.set(value)
                    onAnyQrDetected()
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }
}

@Composable
private fun CameraPreviewWithQrAnalyzer(
    onAnyQrDetected: () -> Unit,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner
) {
    val context = LocalContext.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    var cameraProvider: ProcessCameraProvider? by remember { mutableStateOf(null) }

    DisposableEffect(Unit) {
        onDispose {
            cameraProvider?.unbindAll()
            cameraProvider = null
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        update = { previewView ->
            if (cameraProvider != null) return@AndroidView

            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                val provider = providerFuture.get()
                cameraProvider = provider

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(
                            analysisExecutor,
                            AnyQrAnalyzer(onAnyQrDetected = onAnyQrDetected)
                        )
                    }

                try {
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                } catch (_: Throwable) { }
            }, ContextCompat.getMainExecutor(context))
        }
    )
}

/**
 * Texto con doble borde:
 * - borde negro por fuera
 * - borde blanco grueso
 * - relleno blanco
 *
 * outerStrokePx e innerStrokePx están en píxeles reales (px = pixels).
 */
@Composable
fun DoubleOutlinedText(
    modifier: Modifier = Modifier,
    text: String,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: TextUnit,
    fillColor: Color,
    innerStrokeColor: Color,
    innerStrokePx: Float,
    outerStrokeColor: Color,
    outerStrokePx: Float,
    textAlign: TextAlign = TextAlign.Start
) {
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        textAlign = textAlign
    )

    // Para que el negro quede "por fuera" del blanco:
    val outerWidth = innerStrokePx + (outerStrokePx * 2f)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // 1) borde negro exterior (más grande)
        Text(
            text = text,
            maxLines = 1,
            style = baseStyle.copy(
                color = outerStrokeColor,
                drawStyle = Stroke(width = outerWidth)
            )
        )

        // 2) borde blanco grueso (más chico)
        Text(
            text = text,
            maxLines = 1,
            style = baseStyle.copy(
                color = innerStrokeColor,
                drawStyle = Stroke(width = innerStrokePx)
            )
        )

        // 3) relleno
        Text(
            text = text,
            maxLines = 1,
            style = baseStyle.copy(color = fillColor)
        )
    }
}

/**
 * Texto con borde (stroke) + relleno (fill).
 * strokePx está en píxeles reales (px = pixels).
 */
@Composable
fun OutlinedText(
    modifier: Modifier = Modifier,
    text: String,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: TextUnit,
    fillColor: Color,
    strokeColor: Color,
    strokePx: Float,
    textAlign: TextAlign = TextAlign.Start
) {
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        textAlign = textAlign
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            maxLines = 1,
            style = baseStyle.copy(
                color = strokeColor,
                drawStyle = Stroke(width = strokePx)
            )
        )
        Text(
            text = text,
            maxLines = 1,
            style = baseStyle.copy(color = fillColor)
        )
    }
}
