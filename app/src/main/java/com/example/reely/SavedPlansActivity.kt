package com.example.reely

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class SavedPlansActivity : ComponentActivity() {

    // null means the plans are still loading.
    private var reels by mutableStateOf<List<SavedReel>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ReelyTheme {
                SavedPlansScreen(
                    reels = reels,
                    onOpenFilmingAssistant = { reel -> openFilmingAssistant(reel) },
                    onDelete = { reel -> deletePlan(reel) },
                    onBack = { finish() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadSavedPlans()
    }

    private fun openFilmingAssistant(reel: SavedReel) {
        val intent = Intent(this, FilmingAssistantActivity::class.java)
        intent.putExtra("TOPIC", reel.topic)
        startActivity(intent)
    }

    private fun loadSavedPlans() {
        ReelyDatabase.databaseExecutor.execute {
            try {
                val database = ReelyDatabase.getInstance(applicationContext)
                val loaded: List<SavedReel> = database.savedReelDao().getAll()

                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    reels = loaded
                }
            } catch (exception: Exception) {
                Log.e("SavedPlansActivity", "Error loading saved plans", exception)

                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    reels = emptyList()
                    Toast.makeText(
                        this,
                        "Error loading saved plans",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun deletePlan(reel: SavedReel) {
        ReelyDatabase.databaseExecutor.execute {
            try {
                val database = ReelyDatabase.getInstance(applicationContext)
                database.savedReelDao().delete(reel)

                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    Toast.makeText(this, "Plan deleted", Toast.LENGTH_SHORT).show()
                    loadSavedPlans()
                }
            } catch (exception: Exception) {
                Log.e("SavedPlansActivity", "Error deleting plan", exception)

                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    Toast.makeText(
                        this,
                        "Could not delete the plan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}

@Composable
fun SavedPlansScreen(
    reels: List<SavedReel>?,
    onOpenFilmingAssistant: (SavedReel) -> Unit,
    onDelete: (SavedReel) -> Unit,
    onBack: () -> Unit
) {
    var planToDelete by remember { mutableStateOf<SavedReel?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Saved plans",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Stored on this device",
                        color = ReelyPurple,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            if (reels != null && reels.isEmpty()) {
                item {
                    Text(
                        text = "No saved plans yet. Create a reel plan and tap Save Plan.",
                        color = ReelyMuted,
                        fontSize = 16.sp
                    )
                }
            }

            items(reels ?: emptyList(), key = { it.id }) { reel ->
                SavedReelCard(
                    reel = reel,
                    onOpenFilmingAssistant = { onOpenFilmingAssistant(reel) },
                    onDeleteClicked = { planToDelete = reel }
                )
            }

            item {
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF303440),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Back to Home")
                }
            }
        }
    }

    planToDelete?.let { reel ->
        AlertDialog(
            onDismissRequest = { planToDelete = null },
            title = { Text("Delete this plan?") },
            text = { Text(reel.topic) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(reel)
                        planToDelete = null
                    }
                ) {
                    Text("Delete", color = Color(0xFFFF7675))
                }
            },
            dismissButton = {
                TextButton(onClick = { planToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SavedReelCard(
    reel: SavedReel,
    onOpenFilmingAssistant: () -> Unit,
    onDeleteClicked: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ReelyCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${reel.category} • ${reel.style}",
                color = ReelyPurple,
                fontSize = 14.sp
            )

            Text(
                text = reel.topic,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            )

            CardSection("FILMING GUIDE", Color(0xFFA5D6A7), reel.filmingGuide, ReelyMuted)
            CardSection("CAPTION", Color(0xFFFFCC80), reel.caption, ReelyMuted)

            Text(
                text = reel.hashtags,
                color = Color(0xFF81D4FA),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = onOpenFilmingAssistant,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C5CE7),
                        contentColor = Color.White
                    )
                ) {
                    Text("Filming Assistant")
                }

                Button(
                    onClick = onDeleteClicked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD63031),
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
private fun CardSection(title: String, titleColor: Color, body: String, bodyColor: Color) {
    Text(
        text = title,
        color = titleColor,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = body,
        color = bodyColor,
        fontSize = 14.sp,
        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
    )
}