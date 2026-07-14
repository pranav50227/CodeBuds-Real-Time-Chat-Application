package com.app.chatapp.features.auth.ui

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.chatapp.core.designsystem.ChatAppTheme

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun InterestsScreen(
    onContinueClick: (List<String>) -> Unit
) {
    val suggestions = listOf(
        "KOTLIN", "JAVA", "PYTHON", "JAVASCRIPT", "TYPESCRIPT", "SWIFT", "DART", "GO", "RUST", "CPP",
        "ANDROID SDK", "JETPACK COMPOSE", "FLUTTER", "REACT NATIVE", "IOS SDK",
        "SPRING BOOT", "NODE.JS", "DJANGO", "FLASK", "FASTAPI",
        "REACT", "VUE", "ANGULAR", "NEXT.JS",
        "FIREBASE", "MONGODB", "POSTGRESQL", "MYSQL", "REDIS",
        "DOCKER", "KUBERNETES", "AWS", "AZURE", "GOOGLE CLOUD",
        "MACHINE LEARNING", "DATA SCIENCE", "CYBERSECURITY"
    )

    val chipColors = listOf(
        Color(0xFFFF0000), // Pure Red
        Color(0xFFFF7F00), // Orange
        Color(0xFFFFFF00), // Yellow
        Color(0xFF00FF00), // Green
        Color(0xFF0000FF), // Blue
        Color(0xFF4B0082), // Indigo
        Color(0xFF8B00FF), // Violet
        Color(0xFFFF1493), // Deep Pink
        Color(0xFF00FFFF), // Cyan
        Color(0xFFADFF2F), // Green Yellow
        Color(0xFFFF4500), // Orange Red
        Color(0xFF7FFF00), // Chartreuse
        Color(0xFF0D47A1), // Dark Blue (for Flutter)
        Color(0xFFFF00FF), // Fuchsia
        Color(0xFF00FF7F), // Spring Green
    )

    var selectedInterests by remember { mutableStateOf(setOf<String>()) }
    var customInterest by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Animated background gradient colors (Yellow tones removed)
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    
    val color1 by infiniteTransition.animateColor(
        initialValue = Color(0xFFE1F5FE), // Light Blue
        targetValue = Color(0xFFF3E5F5), // Lavender
        animationSpec = infiniteRepeatable(
            animation = tween<Color>(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c1"
    )
    val color2 by infiniteTransition.animateColor(
        initialValue = Color(0xFFFCE4EC), // Light Pink
        targetValue = Color(0xFFE0F2F1), // Light Teal
        animationSpec = infiniteRepeatable(
            animation = tween<Color>(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c2"
    )
    val color3 by infiniteTransition.animateColor(
        initialValue = Color(0xFFEDE7F6), // Deep Purple Light
        targetValue = Color(0xFFE8EAF6), // Indigo Light
        animationSpec = infiniteRepeatable(
            animation = tween<Color>(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c3"
    )

    val backgroundGradient = Brush.verticalGradient(listOf(color1, color2, color3))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Technology Interests",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.Black,
                            letterSpacing = 2.sp
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Select your technologies",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black
                    ),
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Text(
                    text = "Choose 5 to 10 technologies you are interested in.",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                if (errorMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                        modifier = Modifier.padding(bottom = 16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // Custom Input with Gradient Border
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(Color.Cyan, Color.Magenta)),
                            shape = MaterialTheme.shapes.extraLarge
                        )
                        .padding(2.dp)
                ) {
                    OutlinedTextField(
                        value = customInterest,
                        onValueChange = { customInterest = it },
                        placeholder = { Text("Add custom technology", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, shape = MaterialTheme.shapes.extraLarge),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (customInterest.isNotBlank()) {
                                        val upperCaseInterest = customInterest.trim().uppercase()
                                        if (selectedInterests.size < 10) {
                                            selectedInterests = selectedInterests + upperCaseInterest
                                            customInterest = ""
                                            errorMessage = null
                                        } else {
                                            errorMessage = "Maximum 10 interests allowed"
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(40.dp)
                                    .background(
                                        brush = Brush.linearGradient(listOf(Color(0xFFFF5722), Color(0xFFFFC107))),
                                        shape = MaterialTheme.shapes.extraLarge
                                    )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                            }
                        },
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Suggestions Chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    suggestions.forEachIndexed { index, tech ->
                        val isSelected = selectedInterests.contains(tech)
                        val colorIndex = index % chipColors.size
                        val baseColor = chipColors[colorIndex]
                        
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    selectedInterests = selectedInterests - tech
                                    errorMessage = null
                                } else {
                                    if (selectedInterests.size < 10) {
                                        selectedInterests = selectedInterests + tech
                                        errorMessage = null
                                    } else {
                                        errorMessage = "Maximum 10 interests allowed"
                                    }
                                }
                            },
                            label = { 
                                Text(
                                    tech,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                ) 
                            },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            } else null,
                            shape = MaterialTheme.shapes.extraLarge,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = baseColor.copy(alpha = 0.2f),
                                labelColor = if (baseColor.luminance() > 0.5f) Color.Black else baseColor,
                                selectedContainerColor = baseColor,
                                selectedLabelColor = if (baseColor.luminance() > 0.5f) Color.Black else Color.White,
                                selectedLeadingIconColor = if (baseColor.luminance() > 0.5f) Color.Black else Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = baseColor,
                                selectedBorderColor = Color.Black,
                                borderWidth = 2.dp,
                                selectedBorderWidth = 3.dp,
                                enabled = true,
                                selected = isSelected
                            )
                        )
                    }
                }
                
                // Custom Added Section
                val customAdded = selectedInterests.filter { !suggestions.contains(it) }
                if (customAdded.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        "Custom Gems", 
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.Black,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        customAdded.forEachIndexed { index, tech ->
                            val colorIndex = (suggestions.size + index) % chipColors.size
                            val baseColor = chipColors[colorIndex]
                            InputChip(
                                selected = true,
                                onClick = { selectedInterests = selectedInterests - tech },
                                label = { Text(tech, fontWeight = FontWeight.Black, fontSize = 14.sp) },
                                trailingIcon = { Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                shape = MaterialTheme.shapes.medium,
                                colors = InputChipDefaults.inputChipColors(
                                    selectedContainerColor = baseColor,
                                    labelColor = if (baseColor.luminance() > 0.5f) Color.Black else Color.White,
                                    selectedTrailingIconColor = if (baseColor.luminance() > 0.5f) Color.Black else Color.White
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                val buttonGradient = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFF0000),
                        Color(0xFFFF7F00),
                        Color(0xFFFFFF00),
                        Color(0xFF00FF00),
                        Color(0xFF0000FF),
                        Color(0xFF4B0082),
                        Color(0xFF8B00FF)
                    )
                )

                Button(
                    onClick = {
                        if (selectedInterests.size < 5) {
                            errorMessage = "Please select at least 5 interests (currently ${selectedInterests.size})"
                        } else if (selectedInterests.size > 10) {
                            errorMessage = "Please select at most 10 interests (currently ${selectedInterests.size})"
                        } else {
                            onContinueClick(selectedInterests.toList())
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .graphicsLayer {
                            shadowElevation = 20.dp.toPx()
                            shape = RoundedCornerShape(36.dp)
                            clip = true
                        },
                    shape = RoundedCornerShape(36.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(buttonGradient)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "LAUNCH EXPERIENCE (${selectedInterests.size}/10)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 2.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InterestsScreenPreview() {
    ChatAppTheme {
        InterestsScreen(onContinueClick = {})
    }
}
