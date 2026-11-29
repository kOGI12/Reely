package com.example.reely

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class PlannerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Read the category sent by the Home screen.
        val category = intent.getStringExtra("CATEGORY")
            ?.takeIf { it.isNotBlank() } ?: "General"

        setContent {
            ReelyTheme {
                PlannerScreen(
                    category = category,
                    onGenerate = { topic, style -> openResult(category, topic, style) },
                    onBack = { finish() }
                )
            }
        }
    }

    // Sends the planner choices to the Result screen.
    private fun openResult(category: String, topic: String, style: String) {
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("CATEGORY", category)
        intent.putExtra("TOPIC", topic)
        intent.putExtra("STYLE", style)
        startActivity(intent)
    }
}

@Composable
fun PlannerScreen(
    category: String,
    onGenerate: (topic: String, style: String) -> Unit,
    onBack: () -> Unit
) {
    val styles = listOf("Motivational", "Funny", "Informative", "Aesthetic", "Storytime")

    var topic by rememberSaveable { mutableStateOf("") }
    var style by rememberSaveable { mutableStateOf(styles[0]) }
    var showError by rememberSaveable { mutableStateOf(false) }
    var menuOpen by rememberSaveable { mutableStateOf(false) }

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
                text = "Plan your reel",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Category: $category",
                color = ReelyPurple,
                fontSize = 20.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "What is your video about?",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 24.dp)
            )

            OutlinedTextField(
                value = topic,
                onValueChange = {
                    topic = it.take(120)
                    if (it.isNotBlank()) showError = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                singleLine = true,
                isError = showError,
                placeholder = { Text("For example: budget meal prep") },
                supportingText = {
                    if (showError) Text("Please enter a reel topic")
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReelyPurple,
                    unfocusedBorderColor = ReelyPurple,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = ReelyPurple
                )
            )

            Text(
                text = "Choose a style",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 24.dp)
            )

            Box(modifier = Modifier.padding(top = 8.dp)) {
                OutlinedButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text(text = "$style  \u25BE", color = Color.White, fontSize = 18.sp)
                }

                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false }
                ) {
                    styles.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                style = option
                                menuOpen = false
                            }
                        )
                    }
                }
            }

            Text(
                text = "Reely will use your category, topic and style to suggest " +
                        "a filming guide, caption and hashtags.",
                color = ReelyMuted,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 24.dp)
            )

            Button(
                onClick = {
                    val cleanTopic = topic.trim()
                    if (cleanTopic.isEmpty()) {
                        showError = true
                    } else {
                        onGenerate(cleanTopic, style)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(top = 24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ReelyPurple,
                    contentColor = ReelyOnPurple
                )
            ) {
                Text(text = "Generate Reel Plan", fontSize = 16.sp)
            }

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF303440),
                    contentColor = Color.White
                )
            ) {
                Text(text = "Back to Categories")
            }
        }
    }
}