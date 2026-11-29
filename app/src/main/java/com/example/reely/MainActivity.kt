package com.example.reely

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ReelyTheme {
                HomeScreen(
                    onCategorySelected = { category -> openPlanner(category) },
                    onSavedPlansClicked = { openSavedPlans() }
                )
            }
        }
    }

    // Sends the chosen category to the Planner screen.
    private fun openPlanner(category: String) {
        val intent = Intent(this, PlannerActivity::class.java)
        intent.putExtra("CATEGORY", category)
        startActivity(intent)
    }

    private fun openSavedPlans() {
        startActivity(Intent(this, SavedPlansActivity::class.java))
    }
}

@Composable
fun HomeScreen(
    onCategorySelected: (String) -> Unit,
    onSavedPlansClicked: () -> Unit
) {
    // Button label to the category value sent to the Planner.
    val categories = listOf(
        "Gym and Fitness" to "Gym",
        "Food and Recipes" to "Food",
        "Gaming" to "Gaming",
        "Study and College" to "Study",
        "Something Else" to "General"
    )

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
                text = "Reely",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Your idea. Your next reel.",
                color = ReelyPurple,
                fontSize = 20.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "Get a filming guide, caption and hashtags for your next short video.",
                color = ReelyMuted,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 16.dp)
            )

            Text(
                text = "Choose your content",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 32.dp, bottom = 12.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { (label, category) ->
                    Button(
                        onClick = { onCategorySelected(category) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ReelyPurple,
                            contentColor = ReelyOnPurple
                        )
                    ) {
                        Text(text = label, fontSize = 16.sp)
                    }
                }

                OutlinedButton(
                    onClick = onSavedPlansClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text(text = "Saved Plans", fontSize = 16.sp, color = ReelyPurple)
                }
            }

            Text(
                text = "Simple content planning. No account needed.",
                color = ReelyMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}