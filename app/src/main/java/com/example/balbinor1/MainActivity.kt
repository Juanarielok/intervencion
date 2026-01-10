package com.example.balbinor1
import androidx.compose.ui.text.style.TextAlign
import android.os.Bundle
import android.util.Log

import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import com.google.maps.android.compose.Polyline
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLngBounds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder

import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.launch
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.balbinor1.ui.theme.BALBINOR1Theme

// Asegurate de tener: app/src/main/res/font/lit.ttf
private val LitFontFamily = FontFamily(
    Font(resId = R.font.lit, weight = FontWeight.Normal)
)
private val Lit2FontFamily = FontFamily(
    Font(resId = R.font.litt, weight = FontWeight.Normal)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ✅ ACÁ (ANTES del setContent)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE


        setContent {
            BALBINOR1Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot()

                }
            }
        }
    }
}
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AppRoot() {
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(initialPage = 0) { 2 }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    val clientesPendientes = 0 // o el número real cuando lo tengas

    androidx.compose.foundation.pager.HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        when (page) {
            0 -> MainMenu(
                clientesPendientes = clientesPendientes,
                onComenzar = { scope.launch { pagerState.animateScrollToPage(1) } } // <-- ahora va al 1
            )
            1 -> if (pagerState.currentPage == 1) PantallaChofer() else Box(Modifier.fillMaxSize())

        }
    }
}

@Composable
fun PantallaChofer() {
    // Variables (después vendrán del backend/API - Application Programming Interface)
    var lugarDestino by remember { mutableStateOf("Avenida Fontana 742 y 48 Centenario") }
    var personaAtiende by remember { mutableStateOf("Atiende: Laura Gómez") }
    var concretados by remember { mutableStateOf(0) } // <- tu número


    // ✅ ACÁ MISMO (ANTES del Column)
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 1.dp)
            .padding(top = 32.dp), // <- MÁS ABAJO (antes 16.dp)
        verticalArrangement = Arrangement.Top
    ) {

        // --- FILA DEL “MAPA” + ICONOS POR FUERA ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Top
        ) {
            // Icono izquierdo
            Column(
                modifier = Modifier
                    .width(38.dp)
                    .padding(top = 6.dp), // <- apenas más abajo también
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
               //////// IconButton(onClick = { backDispatcher?.onBackPressed() }) {
                  ///////  Icon(
            ///////         painter = painterResource(id = R.drawable.flecha),
            ///////         contentDescription = "Flecha",
            ///////       modifier = Modifier.size(28.dp),
            ///////         tint = Color(0xFF5000FF) // #5000FF
            ///////      )
            ///////    }

            }

            Spacer(modifier = Modifier.width(1.dp))

            // Área del GPS (por ahora placeholder)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(510.dp)
                    .border(BorderStroke(1.dp, Color.Black), RoundedCornerShape(8.dp))
                    .background(Color(0xFFF4F4F4), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                GpsMapBox(destinoDireccion = lugarDestino) // usa tu dirección hardcodeada
            }

            Spacer(modifier = Modifier.width(1.dp))

            // 3 ICONOS (SVG convertidos a VectorDrawable XML en res/drawable)
            Column(
                modifier = Modifier
                    .width(44.dp)
                    .padding(top = 6.dp), // <- apenas más abajo también
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(onClick = { }, modifier = Modifier.requiredSize(56.dp)) {
                    Icon(
                        painter = painterResource(id = R.drawable.ppl1),
                        contentDescription = "CONCRETADOS",
                        // <- MÁS GRANDE (antes 36.dp)
                        tint = Color.Black               // <-- CLAVE: forzamos color
                    )
                }

                Spacer(modifier = Modifier.height(0.dp)) // <- 20px exactos

                Box {
                    // Outline (1px negro)
                    Text(
                        text = concretados.toString(),
                        fontFamily = Lit2FontFamily,
                        fontSize = 40.sp,
                        color = Color.Black,
                        style = TextStyle(
                            drawStyle = Stroke(width = 5f, join = StrokeJoin.Round)
                        )
                    )

                    // Relleno (blanco)
                    Text(
                        text = concretados.toString(),
                        fontFamily = Lit2FontFamily,
                        fontSize = 40.sp,
                        color = Color(0xFF00FEFD)
                    )
                }
               //
                // /* IconButton(onClick = { }) {
                ////    Icon(
                     /////   painter = painterResource(id = R.drawable.ppl1),
                   /////     contentDescription = "TIEMPO RECORRIDO",
                  /////      modifier = Modifier.size(97.dp),
                 //////       tint = Color.Black               // <-- CLAVE: forzamos color
               /////     )
           ////     }
            /////    IconButton(onClick = { }) {
                ////    Icon(
                    ////    painter = painterResource(id = R.drawable.ppl1),
                      ///  contentDescription = "ACCESIBILIDAD",
                     ////   modifier = Modifier.size(97.dp),
                    ////    tint = Color.Black               // <-- CLAVE: forzamos color
                  ////  )
               ///// }
            }
        }

        // --- TEXTOS ABAJO, JUSTO DEBAJO DEL ÁREA GPS ---
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedColorText(
            text = lugarDestino,
            fillColor = Color(0xFF5811FF), // #5811FF // #F9D904 #5811FF
            fontSizeSp = 32,
            outlineWidthPx = 0f
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedColorText(
            text = personaAtiende,
            fillColor = Color(0xFFFF9800),
            fontSizeSp = 30,
            outlineWidthPx = 0f
        )

        Spacer(modifier = Modifier.height(15.dp))

        // --- BOTONES ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(20.dp)) // 20dp = density-independent pixels (unidad independiente de densidad)
            // BOTÓN 1 (Amarillo)
            Button(
                onClick = { },
                modifier = Modifier
                    .width(150.dp)   // menos ancho
                    .height(120.dp), // más alto
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFFF1B), // #FFFF1B
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(),  contentAlignment = Alignment.Center) {

                    // SVG (ideal: VectorDrawable en res/drawable)
                    Icon(
                        painter = painterResource(id = R.drawable.ppl2),
                        contentDescription = null,
                        modifier = Modifier
                            .size(104.dp)
                            .align(Alignment.Center),
                        tint = Color.Unspecified // respeta colores del SVG si aplica
                    )

                    // Texto siempre abajo
                    Text(
                        text = "",
                        fontFamily = LitFontFamily,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    )
                }
            }

            // BOTÓN 2 (Blanco con marco negro)
            OutlinedButton(
                onClick = { },
                modifier = Modifier
                    .width(150.dp)   // menos ancho
                    .height(120.dp), // más alto
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(2.dp, Color.Black),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {

                    // SVG
                    Icon(
                        painter = painterResource(id = R.drawable.ppl3),
                        contentDescription = null,
                        modifier = Modifier
                            .size(104.dp)
                            .align(Alignment.Center),
                        tint = Color.Unspecified
                    )

                    // Texto siempre abajo
                    Text(
                        text = "",
                        fontFamily = LitFontFamily,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp) )
                }
            }
        }
    }
}

@Composable
fun OutlinedColorText(
    text: String,
    fillColor: Color,
    fontSizeSp: Int,
    outlineWidthPx: Float,
    modifier: Modifier = Modifier
) {
    val base = TextStyle(
        fontFamily = LitFontFamily,
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.ExtraBold
    )


    Box(modifier = modifier.fillMaxWidth()) {
        // Contorno (stroke)
        Text(
            text = text,
            color = Color.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(), // <- FALTABA ESTO
            style = base.copy(
                drawStyle = Stroke(
                    width = outlineWidthPx,
                    join = StrokeJoin.Round
                )
            )
        )
        // Relleno (fill)
        Text(
            text = text,
            color = fillColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(), // <- FALTABA ESTO
            style = base
        )
    }
}
@Composable
fun GpsMapBox(destinoDireccion: String) {
    val context = LocalContext.current
    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }
    val http = remember { OkHttpClient() }

    // Permisos
    var fineGranted by remember { mutableStateOf(false) }
    var coarseGranted by remember { mutableStateOf(false) }

    fun refreshPermissionState() {
        fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        coarseGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        fineGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        coarseGranted = perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(Unit) {
        refreshPermissionState()
        if (!fineGranted && !coarseGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val hasLocationPermission = fineGranted || coarseGranted

    // Ubicación
    var myLatLng by remember { mutableStateOf<LatLng?>(null) }
    var loadingLoc by remember { mutableStateOf(false) }

    LaunchedEffect(hasLocationPermission, fineGranted, coarseGranted) {
        if (!hasLocationPermission) return@LaunchedEffect
        loadingLoc = true

        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                myLatLng = LatLng(loc.latitude, loc.longitude)
                loadingLoc = false
            } else {
                val prio = if (fineGranted) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
                fused.getCurrentLocation(prio, null).addOnSuccessListener { loc2 ->
                    if (loc2 != null) myLatLng = LatLng(loc2.latitude, loc2.longitude)
                    loadingLoc = false
                }.addOnFailureListener { loadingLoc = false }
            }
        }.addOnFailureListener { loadingLoc = false }
    }

    val cameraPositionState: CameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            myLatLng ?: LatLng(-34.6037, -58.3816),
            14f
        )
    }

    // Destino + ruta
    var destLatLng by remember { mutableStateOf<LatLng?>(null) }
    var routePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }
    var loadingRoute by remember { mutableStateOf(false) }

    LaunchedEffect(myLatLng, destinoDireccion) {
        val origin = myLatLng ?: return@LaunchedEffect
        if (destinoDireccion.isBlank()) return@LaunchedEffect

        val apiKeyMaps = readMetaDataKey(context, "com.google.android.geo.API_KEY") ?: return@LaunchedEffect
        val apiKeyWeb  = readMetaDataKey(context, "WEB_API_KEY") ?: return@LaunchedEffect


        loadingRoute = true
        try {
            val dest = geocodeToLatLng(
                http, apiKeyWeb, destinoDireccion,
                androidPackage = context.packageName,
                androidCertSha1 = ANDROID_CERT_SHA1
            )

            destLatLng = dest

            if (dest != null) {
                routePoints = computeRoutePolyline(
                    http, apiKeyWeb, origin, dest,
                    androidPackage = context.packageName,
                    androidCertSha1 = ANDROID_CERT_SHA1
                )

                // encuadrar origen+destino
                val bounds = LatLngBounds.builder()
                    .include(origin)
                    .include(dest)
                    .build()

                // move/animate dentro de LaunchedEffect
                cameraPositionState.move(
                    CameraUpdateFactory.newLatLngBounds(bounds, 120)
                )
            } else {
                routePoints = emptyList()
            }

            Log.d("RUTA", "DESTINO=$destLatLng | PUNTOS=${routePoints.size} | dir=$destinoDireccion")


        } finally {
            loadingRoute = false
        }
    }

    if (!hasLocationPermission) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Necesito permiso de ubicación.",
                fontFamily = LitFontFamily,
                fontSize = 14.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }) { Text("Dar permiso") }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp)),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = true),
            uiSettings = MapUiSettings(myLocationButtonEnabled = true)
        ) {
            // Inicio
            myLatLng?.let { ll ->
                Marker(state = MarkerState(position = ll), title = "Inicio")
            }
            // Destino
            destLatLng?.let { d ->
                Marker(state = MarkerState(position = d), title = "Destino")
            }
            // Ruta
            if (routePoints.isNotEmpty()) {
                Polyline(
                    points = routePoints,
                    color = Color(0xFF1A73E8),
                    width = 14f
                )
            }
        }

        if (loadingLoc || loadingRoute) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33FFFFFF)),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (loadingLoc) "Cargando ubicación…" else "Calculando ruta…",
                    fontFamily = LitFontFamily,
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }
        }
    }
}

private fun readMapsApiKeyFromManifest(context: android.content.Context): String? {
    val ai = context.packageManager.getApplicationInfo(
        context.packageName,
        PackageManager.GET_META_DATA
    )
    return ai.metaData?.getString("com.google.android.geo.API_KEY")
}

///////////8888888888

private fun readMetaDataKey(context: android.content.Context, name: String): String? {
    val ai = context.packageManager.getApplicationInfo(
        context.packageName,
        PackageManager.GET_META_DATA
    )
    return ai.metaData?.getString(name)
}

private const val ANDROID_CERT_SHA1 =
    "3E8D685191939D10BAD5D72B5CC24871093F546B"  // <-- mismo SHA1 pero SIN ":"



private suspend fun geocodeToLatLng(
    http: OkHttpClient,
    apiKey: String,
    address: String,
    androidPackage: String,
    androidCertSha1: String
): LatLng? = withContext(Dispatchers.IO) {
    val encoded = URLEncoder.encode(address, "UTF-8")
    val url = "https://maps.googleapis.com/maps/api/geocode/json?address=$encoded&key=$apiKey"

    val req = Request.Builder()
        .url(url)
        .get()
        .addHeader("X-Android-Package", androidPackage)
        .addHeader("X-Android-Cert", androidCertSha1)
        .build()

    http.newCall(req).execute().use { resp ->
        Log.d("RUTA", "GEOCODE HTTP=${resp.code}")

        if (!resp.isSuccessful) return@withContext null
        val body = resp.body?.string() ?: return@withContext null
        val json = JSONObject(body)
        val status = json.optString("status")
        val err = json.optString("error_message")
        Log.d("RUTA", "GEOCODE status=$status err=$err")

        val results = json.optJSONArray("results") ?: return@withContext null
        if (results.length() == 0) return@withContext null
        val loc = results.getJSONObject(0)
            .getJSONObject("geometry")
            .getJSONObject("location")
        LatLng(loc.getDouble("lat"), loc.getDouble("lng"))
    }
}

private suspend fun computeRoutePolyline(
    http: OkHttpClient,
    apiKey: String,
    origin: LatLng,
    dest: LatLng,
    androidPackage: String,
    androidCertSha1: String
): List<LatLng> = withContext(Dispatchers.IO) {
    val url = "https://routes.googleapis.com/directions/v2:computeRoutes"

    val payload = JSONObject()
        .put("origin", JSONObject().put("location", JSONObject().put("latLng",
            JSONObject().put("latitude", origin.latitude).put("longitude", origin.longitude)
        )))
        .put("destination", JSONObject().put("location", JSONObject().put("latLng",
            JSONObject().put("latitude", dest.latitude).put("longitude", dest.longitude)
        )))
        .put("travelMode", "DRIVE")
        .put("routingPreference", "TRAFFIC_AWARE")

    val body = payload.toString().toRequestBody("application/json".toMediaType())

    val req = Request.Builder()
        .url(url)
        .post(body) // <-- POST
        .addHeader("X-Goog-Api-Key", apiKey)
        .addHeader("X-Goog-FieldMask", "routes.polyline.encodedPolyline")
        .addHeader("X-Android-Package", androidPackage)
        .addHeader("X-Android-Cert", androidCertSha1)
        .build()



    http.newCall(req).execute().use { resp ->
        Log.d("RUTA", "ROUTES HTTP=${resp.code}")

        if (!resp.isSuccessful) return@withContext emptyList()
        val txt = resp.body?.string() ?: return@withContext emptyList()
        val json = JSONObject(txt)
        val routes = json.optJSONArray("routes") ?: return@withContext emptyList()
        if (routes.length() == 0) return@withContext emptyList()
        val enc = routes.getJSONObject(0)
            .getJSONObject("polyline")
            .getString("encodedPolyline")
        decodePolyline(enc)
    }
}

private fun decodePolyline(encoded: String): List<LatLng> {
    val poly = ArrayList<LatLng>()
    var index = 0
    var lat = 0
    var lng = 0

    while (index < encoded.length) {
        var b: Int
        var shift = 0
        var result = 0
        do {
            b = encoded[index++].code - 63
            result = result or ((b and 0x1f) shl shift)
            shift += 5
        } while (b >= 0x20)
        val dlat = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
        lat += dlat

        shift = 0
        result = 0
        do {
            b = encoded[index++].code - 63
            result = result or ((b and 0x1f) shl shift)
            shift += 5
        } while (b >= 0x20)
        val dlng = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
        lng += dlng

        poly.add(LatLng(lat / 1E5, lng / 1E5))
    }
    return poly
}


@Preview(showBackground = true)
@Composable
fun PantallaChoferPreview() {
    BALBINOR1Theme {
        PantallaChofer()
    }



}
////////sin gps integrado