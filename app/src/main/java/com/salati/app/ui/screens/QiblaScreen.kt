package com.salati.app.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salati.app.service.PrayerCalculator
import com.salati.app.ui.theme.EmeraldPrimary
import com.salati.app.ui.theme.GoldAccent
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    cityName: String,
    latitude: Double,
    longitude: Double
) {
    val context = LocalContext.current
    val qiblaBearing = remember(latitude, longitude) {
        PrayerCalculator.getQiblaDirection(latitude, longitude).toFloat()
    }
    val distanceKm = remember(latitude, longitude) {
        PrayerCalculator.getDistanceToMeccaKm(latitude, longitude)
    }

    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMatrix, event.values)
                        SensorManager.getOrientation(rMatrix, orientation)
                        val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                        azimuth = deg
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        if (SensorManager.getRotationMatrix(rMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rMatrix, orientation)
                            val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                            azimuth = deg
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magnetSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            hasSensor = false
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val animatedAzimuth by animateFloatAsState(targetValue = azimuth, label = "azimuth")
    val diff = ((qiblaBearing - animatedAzimuth + 540f) % 360f) - 180f
    val isAligned = abs(diff) <= 5f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Direction de la Qibla",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$cityName • $distanceKm km de La Mecque",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier.size(290.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 12f

                // Outer ring
                drawCircle(
                    color = if (isAligned) EmeraldPrimary else GoldAccent.copy(alpha = 0.6f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 8f)
                )

                // Rotate dial with compass azimuth
                rotate(degrees = -animatedAzimuth, pivot = center) {
                    // Tick marks
                    for (angle in 0 until 360 step 15) {
                        val rad = Math.toRadians(angle.toDouble())
                        val inner = if (angle % 90 == 0) radius - 26f else radius - 14f
                        val start = Offset(
                            center.x + inner * sin(rad).toFloat(),
                            center.y - inner * cos(rad).toFloat()
                        )
                        val end = Offset(
                            center.x + radius * sin(rad).toFloat(),
                            center.y - radius * cos(rad).toFloat()
                        )
                        drawLine(
                            color = if (angle == 0) Color(0xFFD32F2F) else Color.Gray.copy(alpha = 0.5f),
                            start = start,
                            end = end,
                            strokeWidth = if (angle % 90 == 0) 5f else 2f
                        )
                    }

                    // Qibla needle
                    rotate(degrees = qiblaBearing, pivot = center) {
                        val needlePath = Path().apply {
                            moveTo(center.x, center.y - radius + 24f)
                            lineTo(center.x - 18f, center.y)
                            lineTo(center.x + 18f, center.y)
                            close()
                        }
                        drawPath(
                            path = needlePath,
                            color = if (isAligned) EmeraldPrimary else GoldAccent
                        )
                        // Kaaba square marker at tip
                        drawRect(
                            color = Color(0xFF1A1A1A),
                            topLeft = Offset(center.x - 14f, center.y - radius + 6f),
                            size = androidx.compose.ui.geometry.Size(28f, 28f)
                        )
                    }
                }

                // Center pivot
                drawCircle(
                    color = EmeraldPrimary,
                    radius = 12f,
                    center = center
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isAligned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Angle Qibla : ${qiblaBearing.toInt()}°",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when {
                        !hasSensor -> "Capteur boussole non disponible sur cet appareil. Orientez-vous à ${qiblaBearing.toInt()}° depuis le Nord."
                        isAligned -> "🕋 Vous êtes parfaitement orienté vers la Kaaba !"
                        else -> "Tournez votre téléphone à plat jusqu'à aligner l'icône de la Kaaba."
                    },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
