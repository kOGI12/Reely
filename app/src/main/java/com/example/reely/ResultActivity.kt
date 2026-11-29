package com.example.reely

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ReelPlan(
    val category: String,
    val topic: String,
    val style: String,
    val guide: String,
    val caption: String,
    val hashtags: String
) {
    val summary: String
        get() = "$category • $style\n$topic"

    val fullText: String
        get() = "REELY — REEL PLAN\n\n" +
                "Category: $category\n" +
                "Topic: $topic\n" +
                "Style: $style\n\n" +
                "FILMING GUIDE\n$guide\n\n" +
                "CAPTION\n$caption\n\n" +
                "SUGGESTED HASHTAGS\n$hashtags"
}

class ResultActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Read the information sent by the Planner screen.
        val category = readExtra("CATEGORY", "General")
        val topic = readExtra("TOPIC", "My next video")
        val style = readExtra("STYLE", "Informative")

        val plan = buildPlan(category, topic, style)

        setContent {
            ReelyTheme {
                ResultScreen(
                    plan = plan,
                    onSave = { onResult -> savePlan(plan, onResult) },
                    onPrepareToFilm = { openFilmingAssistant(topic) },
                    onShare = { sharePlan(plan.fullText) },
                    onEdit = { finish() }
                )
            }
        }
    }

    private fun readExtra(key: String, fallback: String): String {
        return intent.getStringExtra(key)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: fallback
    }

    private fun openFilmingAssistant(topic: String) {
        val intent = Intent(this, FilmingAssistantActivity::class.java)
        intent.putExtra("TOPIC", topic)
        startActivity(intent)
    }

    // Saves the plan in the local Room database on a background thread.
    private fun savePlan(plan: ReelPlan, onResult: (Boolean) -> Unit) {
        val reel = SavedReel()
        reel.category = plan.category
        reel.topic = plan.topic
        reel.style = plan.style
        reel.filmingGuide = plan.guide
        reel.caption = plan.caption
        reel.hashtags = plan.hashtags
        reel.createdAt = System.currentTimeMillis()

        ReelyDatabase.databaseExecutor.execute {
            val success = try {
                val database = ReelyDatabase.getInstance(applicationContext)
                val savedId = database.savedReelDao().insert(reel)

                if (savedId <= 0) {
                    throw IllegalStateException(
                        "Database did not return a valid saved plan ID"
                    )
                }
                true
            } catch (exception: Exception) {
                Log.e("ResultActivity", "Could not save reel plan", exception)
                false
            }

            runOnUiThread {
                if (isFinishing || isDestroyed) {
                    return@runOnUiThread
                }

                val message = if (success) {
                    "Reel plan saved on this device"
                } else {
                    "Could not save the plan. Please try again."
                }

                Toast.makeText(
                    this,
                    message,
                    if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                ).show()

                onResult(success)
            }
        }
    }

    private fun sharePlan(fullPlan: String) {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "text/plain"
        shareIntent.putExtra(Intent.EXTRA_TEXT, fullPlan)

        try {
            startActivity(Intent.createChooser(shareIntent, "Share your Reely plan"))
        } catch (exception: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No compatible sharing app is available",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

private enum class SaveState { IDLE, SAVING, SAVED }

@Composable
fun ResultScreen(
    plan: ReelPlan,
    onSave: ((Boolean) -> Unit) -> Unit,
    onPrepareToFilm: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit
) {
    var saveState by rememberSaveable { mutableStateOf(SaveState.IDLE) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        SelectionContainer {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Your reel plan",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = plan.summary,
                    color = ReelyPurple,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                SectionTitle("Filming guide")
                BodyText(plan.guide, ReelyMuted)

                SectionTitle("Caption")
                BodyText(plan.caption, ReelyMuted)

                SectionTitle("Suggested hashtags")
                BodyText(plan.hashtags, ReelyPurple)

                Button(
                    onClick = {
                        saveState = SaveState.SAVING
                        onSave { success ->
                            saveState = if (success) SaveState.SAVED else SaveState.IDLE
                        }
                    },
                    enabled = saveState == SaveState.IDLE,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(top = 24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ReelyPurple,
                        contentColor = ReelyOnPurple
                    )
                ) {
                    Text(
                        text = when (saveState) {
                            SaveState.IDLE -> "Save Plan"
                            SaveState.SAVING -> "Saving..."
                            SaveState.SAVED -> "Plan Saved"
                        },
                        fontSize = 16.sp
                    )
                }

                Button(
                    onClick = onPrepareToFilm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ReelyPurple,
                        contentColor = ReelyOnPurple
                    )
                ) {
                    Text(text = "Prepare to Film", fontSize = 16.sp)
                }

                Button(
                    onClick = onShare,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ReelyPurple,
                        contentColor = ReelyOnPurple
                    )
                ) {
                    Text(text = "Share Full Reel Plan", fontSize = 16.sp)
                }

                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF303440),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Edit Topic or Style")
                }

                Text(
                    text = "Template-based suggestions. Adapt the plan to your content.",
                    color = ReelyMuted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 24.dp)
    )
}

@Composable
private fun BodyText(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        modifier = Modifier.padding(top = 12.dp)
    )
}

// ---------- Plan generation (same templates as before) ----------

fun buildPlan(category: String, topic: String, style: String): ReelPlan {
    val hook = createHook(topic, style)
    val shots = createShotList(category, topic)
    val ending = createEnding(category)
    val caption = createCaption(topic, style, ending)
    val hashtags = createHashtags(category)

    val guide = "Suggested length: about 20–30 seconds\n\n" +
            "OPENING — 0–3 seconds\n" +
            "Say or display:\n\"$hook\"\n\n" +
            "MAIN CLIPS — 3–23 seconds\n" +
            shots + "\n\n" +
            "ENDING — 23–30 seconds\n" +
            ending + "\n\n" +
            "STYLE TIP\n" +
            createStyleTip(style)

    return ReelPlan(category, topic, style, guide, caption, hashtags)
}

private fun createHook(topic: String, style: String): String = when (style) {
    "Motivational" -> "Making progress with $topic — one step at a time."
    "Funny" -> "POV: you thought $topic would be easy."
    "Aesthetic" -> "A closer look at $topic."
    "Storytime" -> "Here is what happened when I tried $topic."
    else -> "Here are three things to know about $topic."
}

private fun createShotList(category: String, topic: String): String = when (category) {
    "Gym" -> "1. Introduce \"$topic\" with a setup or equipment shot.\n" +
            "2. Show a short demonstration relevant to your topic.\n" +
            "3. Add a second angle and one useful tip as text.\n" +
            "4. Finish with your result, takeaway or progress."

    "Food" -> "1. Show the food or ingredients for \"$topic\".\n" +
            "2. Film the key preparation steps.\n" +
            "3. Add quantities or helpful details as text.\n" +
            "4. Show the finished dish and your reaction."

    "Gaming" -> "1. Introduce \"$topic\" with a relevant gameplay clip.\n" +
            "2. Show a highlight or demonstrate your main point.\n" +
            "3. Add commentary or a short reaction.\n" +
            "4. End with the result or your verdict."

    "Study" -> "1. Introduce \"$topic\" with a desk or notes shot.\n" +
            "2. Demonstrate your method or routine.\n" +
            "3. Add one practical tip as text.\n" +
            "4. Show the outcome or summarise what you learned."

    else -> "1. Show a clip that introduces \"$topic\".\n" +
            "2. Demonstrate your first main point.\n" +
            "3. Add another example or useful detail.\n" +
            "4. Finish with a clear takeaway."
}

private fun createEnding(category: String): String = when (category) {
    "Gym" -> "Save this for your next gym session."
    "Food" -> "Save this idea for your next meal."
    "Gaming" -> "What is your take? Leave a comment."
    "Study" -> "Save this for your next study session."
    else -> "Save this idea and share your thoughts."
}

private fun createCaption(topic: String, style: String, ending: String): String =
    when (style) {
        "Motivational" -> "$topic — small steps, steady progress.\n$ending"

        "Funny" -> "$topic — expectations versus reality.\n" +
                "Please tell me I am not the only one.\n$ending"

        "Aesthetic" -> "A few favourite moments from $topic.\n$ending"

        "Storytime" -> "The story behind $topic — here is what I learned.\n$ending"

        else -> "A quick guide to $topic with a few useful takeaways.\n$ending"
    }

private fun createHashtags(category: String): String = when (category) {
    "Gym" -> "#Gym #Fitness #Training #Workout #GymRoutine"
    "Food" -> "#Food #Cooking #Recipes #MealIdeas #FoodCreator"
    "Gaming" -> "#Gaming #Gameplay #Gamer #GamingClips #GameHighlights"
    "Study" -> "#Study #College #StudyTips #StudentLife #Productivity"
    else -> "#ContentCreator #Reels #ShortVideo #CreativeIdeas"
}

private fun createStyleTip(style: String): String = when (style) {
    "Motivational" -> "Show a challenge, the effort involved, and a realistic step forward."
    "Funny" -> "Set up an expectation, then reveal the unexpected result."
    "Aesthetic" -> "Use consistent lighting, close-ups and a simple visual theme."
    "Storytime" -> "Explain the situation, what happened, and what you learned."
    else -> "Make three clear points and use short on-screen labels."
}