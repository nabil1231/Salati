package com.salati.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.salati.app.service.PrayerAlarmReceiver
import com.salati.app.service.PrayerCalculator
import com.salati.app.ui.screens.HadithScreen
import com.salati.app.ui.screens.KidsGamesScreen
import com.salati.app.ui.screens.PrayerScreen
import com.salati.app.ui.screens.ProphetsScreen
import com.salati.app.ui.screens.QiblaScreen
import com.salati.app.ui.screens.QuranScreen
import com.salati.app.ui.theme.SalatiTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SalatiTheme {
                SalatiApp()
            }
        }
    }
}

@Composable
fun SalatiApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("salati_prefs", Context.MODE_PRIVATE) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var cityName by remember { mutableStateOf(prefs.getString("city_name", "Casablanca") ?: "Casablanca") }
    var latitude by remember { mutableDoubleStateOf(prefs.getFloat("latitude", 33.5731f).toDouble()) }
    var longitude by remember { mutableDoubleStateOf(prefs.getFloat("longitude", -7.5898f).toDouble()) }
    var methodId by remember { mutableStateOf(prefs.getString("method_id", "HABOUS") ?: "HABOUS") }
    var lastReadSurah by remember { mutableIntStateOf(prefs.getInt("last_surah", 1)) }
    var kidsStars by remember { mutableIntStateOf(prefs.getInt("kids_stars", 0)) }

    var enabledAlarms by remember {
        mutableStateOf(
            prefs.getStringSet("enabled_alarms", setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"))
                ?: setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA")
        )
    }

    var favoriteHadiths by remember {
        mutableStateOf(
            (prefs.getStringSet("favorite_hadiths", emptySet()) ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet()
        )
    }

    LaunchedEffect(latitude, longitude, methodId, enabledAlarms) {
        val prayers = PrayerCalculator.calculateDailyPrayers(latitude, longitude, methodId)
        PrayerAlarmReceiver.schedulePrayerAlarms(context, prayers, enabledAlarms)
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentGpsLocation(context) { name, lat, lon ->
                cityName = name
                latitude = lat
                longitude = lon
                prefs.edit()
                    .putString("city_name", name)
                    .putFloat("latitude", lat.toFloat())
                    .putFloat("longitude", lon.toFloat())
                    .apply()
            }
        } else {
            Toast.makeText(context, "Permission GPS refusée. Choisissez une ville manuellement.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.AccessTime, contentDescription = "Prières") },
                    label = { Text("Prières", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Qibla") },
                    label = { Text("Qibla", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Coran") },
                    label = { Text("Coran", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "Qissas") },
                    label = { Text("Qissas", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.FormatQuote, contentDescription = "Hadiths") },
                    label = { Text("Hadiths", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Enfants") },
                    label = { Text("Enfants", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> PrayerScreen(
                    cityName = cityName,
                    latitude = latitude,
                    longitude = longitude,
                    methodId = methodId,
                    enabledAlarms = enabledAlarms,
                    onSelectCity = { city ->
                        cityName = city.name
                        latitude = city.latitude
                        longitude = city.longitude
                        methodId = city.defaultMethodId
                        prefs.edit()
                            .putString("city_name", city.name)
                            .putFloat("latitude", city.latitude.toFloat())
                            .putFloat("longitude", city.longitude.toFloat())
                            .putString("method_id", city.defaultMethodId)
                            .apply()
                    },
                    onRequestGps = {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onSelectMethod = { newMethod ->
                        methodId = newMethod
                        prefs.edit().putString("method_id", newMethod).apply()
                    },
                    onToggleAlarm = { key ->
                        val updated = enabledAlarms.toMutableSet()
                        if (updated.contains(key)) updated.remove(key) else updated.add(key)
                        enabledAlarms = updated
                        prefs.edit().putStringSet("enabled_alarms", updated).apply()
                    }
                )
                1 -> QiblaScreen(
                    cityName = cityName,
                    latitude = latitude,
                    longitude = longitude
                )
                2 -> QuranScreen(
                    lastReadSurah = lastReadSurah,
                    onSaveBookmark = { surahNum ->
                        lastReadSurah = surahNum
                        prefs.edit().putInt("last_surah", surahNum).apply()
                    }
                )
                3 -> ProphetsScreen()
                4 -> HadithScreen(
                    favoriteHadithIds = favoriteHadiths,
                    onToggleFavorite = { id ->
                        val updated = favoriteHadiths.toMutableSet()
                        if (updated.contains(id)) updated.remove(id) else updated.add(id)
                        favoriteHadiths = updated
                        prefs.edit().putStringSet("favorite_hadiths", updated.map { it.toString() }.toSet()).apply()
                    }
                )
                5 -> KidsGamesScreen(
                    totalStars = kidsStars,
                    onAddStars = { earned ->
                        kidsStars += earned
                        prefs.edit().putInt("kids_stars", kidsStars).apply()
                    }
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchCurrentGpsLocation(
    context: Context,
    onResult: (String, Double, Double) -> Unit
) {
    try {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = locationManager.getProviders(true)
        var bestLocation: android.location.Location? = null
        for (provider in providers) {
            val loc = locationManager.getLastKnownLocation(provider) ?: continue
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }

        if (bestLocation != null) {
            val lat = bestLocation.latitude
            val lon = bestLocation.longitude
            var resolvedName = String.format(Locale.US, "GPS (%.2f, %.2f)", lat, lon)
            try {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale.FRENCH).getFromLocation(lat, lon, 1)
                if (!addresses.isNullOrEmpty()) {
                    resolvedName = addresses[0].locality ?: addresses[0].adminArea ?: resolvedName
                }
            } catch (_: Exception) {
            }
            onResult(resolvedName, lat, lon)
            Toast.makeText(context, "Position mise à jour : $resolvedName", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Signal GPS indisponible pour le moment.", Toast.LENGTH_SHORT).show()
        }
    } catch (_: Exception) {
        Toast.makeText(context, "Impossible de récupérer la position GPS.", Toast.LENGTH_SHORT).show()
    }
}
