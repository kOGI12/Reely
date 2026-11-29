package com.example.reely

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sqrt

private val StatusWaiting = Color(0xFFC4B5FD)
private val StatusLow = Color(0xFFA5D6A7)
private val StatusMedium = Color(0xFFFFCC80)
private val StatusHigh = Color(0xFFEF9A9A)

data class MovementUiState(
    val status: String = "Waiting for sensor",
    val statusColor: Color = Color.White,
    val progress: Float = 0f,
    val movementValue: String = "Estimated movement: -- m/s²",
    val advice: String = "Place your phone in your intended filming position.",
    val sensorDetails: String = "Accelerometer: checking availability...",
    val rawReadings: String = "X: --    Y: --    Z: -- m/s²"
)

class FilmingAssistantActivity : ComponentActivity(), SensorEventListener {

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null

    private var uiState by mutableStateOf(MovementUiState())

    private val gravity = FloatArray(3)

    private var previousTimestamp = 0L
    private var firstTimestamp = 0L
    private var lastUiTimestamp = 0L

    private var smoothedMovement = 0.0

    companion object {
        // Initial demonstration thresholds, to be tested and refined.
        private const val LOW_MOVEMENT_LIMIT = 0.35
        private const val HIGH_MOVEMENT_LIMIT = 1.20

        private const val WARMUP_NS = 1_000_000_000L
        private const val UI_INTERVAL_NS = 100_000_000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val topic = intent.getStringExtra("TOPIC")
            ?.takeIf { it.isNotBlank() }
            ?: "Your next reel"

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val sensor = accelerometer
        if (sensor == null) {
            showSensorUnavailable()
        } else {
            uiState = uiState.copy(
                sensorDetails = "Accelerometer: ${sensor.name}\n" +
                        "Raw readings include gravity."
            )
        }

        setContent {
            ReelyTheme {
                FilmingAssistantScreen(
                    topic = topic,
                    state = uiState,
                    onBack = { finish() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        resetMeasurements()

        val manager = sensorManager
        val sensor = accelerometer

        if (manager == null || sensor == null) {
            showSensorUnavailable()
            return
        }

        uiState = uiState.copy(
            status = "Waiting for readings",
            statusColor = StatusWaiting,
            advice = "Keep the phone still briefly while readings settle."
        )

        val registered = manager.registerListener(
            this,
            sensor,
            SensorManager.SENSOR_DELAY_GAME
        )

        if (!registered) {
            uiState = uiState.copy(
                status = "Sensor could not start",
                advice = "Return to your plan and try opening this screen again."
            )
        }
    }

    override fun onPause() {
        sensorManager?.unregisterListener(this)
        super.onPause()
    }

    private fun resetMeasurements() {
        previousTimestamp = 0
        firstTimestamp = 0
        lastUiTimestamp = 0
        smoothedMovement = 0.0

        gravity[0] = 0f
        gravity[1] = 0f
        gravity[2] = 0f

        uiState = uiState.copy(
            progress = 0f,
            movementValue = "Estimated movement: -- m/s²",
            rawReadings = "X: --    Y: --    Z: -- m/s²"
        )
    }

    private fun showSensorUnavailable() {
        uiState = uiState.copy(
            status = "Accelerometer unavailable",
            statusColor = StatusMedium,
            sensorDetails = "This device does not provide an accelerometer.",
            advice = "You can still use your reel plan. " +
                    "Support your phone on a stable surface before filming.",
            progress = 0f
        )
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) {
            return
        }

        // Initialise the gravity estimate from the first reading.
        if (previousTimestamp == 0L) {
            firstTimestamp = event.timestamp
            previousTimestamp = event.timestamp

            System.arraycopy(event.values, 0, gravity, 0, 3)
            return
        }

        val dt = (event.timestamp - previousTimestamp) / 1_000_000_000.0

        previousTimestamp = event.timestamp

        if (dt <= 0) {
            return
        }

        // Low-pass filter estimates gravity.
        // Subtracting that estimate gives approximate movement acceleration.
        val gravityAlpha = 0.5 / (0.5 + dt)

        var squaredMagnitude = 0.0

        for (axis in 0..2) {
            gravity[axis] = (
                    gravityAlpha * gravity[axis] +
                            (1 - gravityAlpha) * event.values[axis]
                    ).toFloat()

            val linearAcceleration = event.values[axis] - gravity[axis]

            squaredMagnitude += linearAcceleration * linearAcceleration
        }

        val movement = sqrt(squaredMagnitude)

        // Smooth the movement value to reduce flickering.
        val smoothingAlpha = exp(-dt / 0.25)

        smoothedMovement = smoothingAlpha * smoothedMovement +
                (1 - smoothingAlpha) * movement

        // Limit visible updates to approximately ten per second.
        if (event.timestamp - lastUiTimestamp < UI_INTERVAL_NS) {
            return
        }

        lastUiTimestamp = event.timestamp

        uiState = uiState.copy(
            rawReadings = String.format(
                Locale.UK,
                "X: %.2f   Y: %.2f   Z: %.2f m/s²",
                event.values[0],
                event.values[1],
                event.values[2]
            )
        )

        if (event.timestamp - firstTimestamp < WARMUP_NS) {
            uiState = uiState.copy(status = "Settling readings...")
            return
        }

        updateMovementFeedback()
    }

    private fun updateMovementFeedback() {
        // Visual scale only: 3 m/s² or above fills the bar.
        val progress = min(smoothedMovement / 3.0, 1.0).toFloat()

        val movementText = String.format(
            Locale.UK,
            "Estimated movement: %.2f m/s²",
            smoothedMovement
        )

        uiState = when {
            smoothedMovement < LOW_MOVEMENT_LIMIT -> uiState.copy(
                status = "Low movement detected",
                statusColor = StatusLow,
                progress = progress,
                movementValue = movementText,
                advice = "Your phone is relatively still. " +
                        "Check your framing and lighting before filming."
            )

            smoothedMovement < HIGH_MOVEMENT_LIMIT -> uiState.copy(
                status = "Hold steady",
                statusColor = StatusMedium,
                progress = progress,
                movementValue = movementText,
                advice = "Some movement is detected. " +
                        "Adjust your grip or support your phone."
            )

            else -> uiState.copy(
                status = "Movement detected",
                statusColor = StatusHigh,
                progress = progress,
                movementValue = movementText,
                advice = "Pause and steady your phone. " +
                        "Try a stable surface or tripod for a fixed shot."
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No additional behaviour is required for this prototype.
    }
}

@Composable
fun FilmingAssistantScreen(
    topic: String,
    state: MovementUiState,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Filming Assistant",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Check your phone movement before filming.",
                color = ReelyPurple,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "Preparing to film: $topic",
                color = ReelyMuted,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 16.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                colors = CardDefaults.cardColors(containerColor = ReelyCard)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "PHONE MOVEMENT",
                        color = ReelyPurple,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = state.status,
                        color = state.statusColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(24.dp)
                            .semantics {
                                contentDescription = "Estimated phone movement level"
                            },
                        color = ReelyPurple,
                        trackColor = Color(0xFF444856)
                    )

                    Text(
                        text = state.movementValue,
                        color = ReelyMuted,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Text(
                        text = state.advice,
                        color = Color.White,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }

            Text(
                text = "Sensor readings",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp)
            )

            Text(
                text = state.sensorDetails,
                color = ReelyMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = state.rawReadings,
                color = ReelyMuted,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "How to use",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp)
            )

            Text(
                text = "1. Position your phone for your planned shot.\n" +
                        "2. Wait for the movement indicator to settle.\n" +
                        "3. Adjust your grip or support if movement is detected.\n" +
                        "4. Return to your plan when you are ready.",
                color = ReelyMuted,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(top = 24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ReelyPurple,
                    contentColor = ReelyOnPurple
                )
            ) {
                Text(text = "Back to Reel Plan", fontSize = 16.sp)
            }

            Text(
                text = "A simple movement aid, not video stabilisation. " +
                        "Low movement does not guarantee a sharp or well-framed recording.",
                color = ReelyMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}