package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainViewModel
import com.example.util.ChemistrySolvers
import kotlin.math.sin

@Composable
fun VirtualLabScreen(viewModel: MainViewModel) {
    val chemA by viewModel.labChemA.collectAsState()
    val chemB by viewModel.labChemB.collectAsState()
    val isMixed by viewModel.isMixTriggered.collectAsState()
    val labResult by viewModel.labResult.collectAsState()
    val waterVolume by viewModel.labWaterVolume.collectAsState()
    val tempValueC by viewModel.labTemperatureValueC.collectAsState()
    val tempUnit by viewModel.labTemperatureUnit.collectAsState()
    val amountA by viewModel.labAmountA.collectAsState()
    val amountB by viewModel.labAmountB.collectAsState()

    val listChemA = listOf("HCl", "KI", "CH3COOH", "CuSO4")
    val listChemB = listOf("NaOH", "Pb(NO3)2", "NaHCO3")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Lab Intro Banner
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Virtual Chemistry Lab",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Mix substances to observe visual simulations.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                )
            }
        }

        // Selection Cards
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Select Reaction Partners",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Partner A selector
                Text("Substance A (Inside Beaker):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listChemA.forEach { chem ->
                        val isSelected = chemA == chem
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.labChemA.value = chem
                                    viewModel.resetLabMix()
                                }
                                .padding(vertical = 10.dp)
                                .testTag("select_lab_a_$chem")
                        ) {
                            Text(
                                text = chem,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Partner B selector
                Text("Substance B (To Be Added):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listChemB.forEach { chem ->
                        val isSelected = chemB == chem
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(1.dp, if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.labChemB.value = chem
                                    viewModel.resetLabMix()
                                }
                                .padding(vertical = 10.dp)
                                .testTag("select_lab_b_$chem")
                        ) {
                            Text(
                                text = chemInShorthand(chem),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Reagent amounts (Stoichiometric weights in grams)
                Text(
                    text = "Adjust Reactant Amounts (Mass in Grams):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))
                
                // Slider A 
                val mwA = getMolarMassHelper(chemA)
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Mass of Chem A ($chemA):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${String.format("%.1f", amountA)} g (${String.format("%.4f", amountA / mwA)} mol)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = amountA,
                            onValueChange = { 
                                viewModel.setLabAmountA(it) 
                                if (isMixed) { viewModel.mixLabChemicals() }
                            },
                            valueRange = 0.5f..50.0f,
                            modifier = Modifier.testTag("slider_amount_a")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Slider B
                val mwB = getMolarMassHelper(chemB)
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Mass of Chem B (${chemInShorthand(chemB)}):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${String.format("%.1f", amountB)} g (${String.format("%.4f", amountB / mwB)} mol)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Slider(
                            value = amountB,
                            onValueChange = { 
                                viewModel.setLabAmountB(it) 
                                if (isMixed) { viewModel.mixLabChemicals() }
                            },
                            valueRange = 0.5f..50.0f,
                            modifier = Modifier.testTag("slider_amount_b")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Mix trigger button
                Button(
                    onClick = { viewModel.mixLabChemicals() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("mix_chemicals_button")
                ) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pour & Mix Substances", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onTertiary)
                }
            }
        }

        // Reaction Environment Configuration Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .testTag("reaction_environment_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Reaction Environment Setup",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left: Water Solvent volume controls
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Solvent (H₂O) Volume",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (waterVolume == 0) "Anhydrous (0 mL)" else "$waterVolume mL",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (waterVolume == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    viewModel.addWater(50)
                                    if (isMixed) { viewModel.mixLabChemicals() }
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .testTag("add_water_btn")
                            ) {
                                Text("+50 mL", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(
                                onClick = {
                                    viewModel.removeWater(50)
                                    if (isMixed) { viewModel.mixLabChemicals() }
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .testTag("remove_water_btn")
                            ) {
                                Text("-50 mL", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Right: Maintaining temperature controls (Celsius and Kelvin)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Maintaining Temp",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                                    .padding(2.dp)
                            ) {
                                listOf("C", "K").forEach { u ->
                                    val isSelected = tempUnit == u
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                RoundedCornerShape(3.dp)
                                            )
                                            .clickable { viewModel.setTemperatureUnit(u) }
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = u,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val currentTempStr = if (tempUnit == "C") {
                            "${Math.round(tempValueC * 10) / 10f} °C"
                        } else {
                            "${Math.round((tempValueC + 273.15f) * 10) / 10f} K"
                        }
                        Text(
                            text = currentTempStr,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (tempValueC >= 100f) MaterialTheme.colorScheme.error else if (tempValueC <= 0f) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    viewModel.adjustTemperature(increase = true)
                                    if (isMixed) { viewModel.mixLabChemicals() }
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .testTag("increase_temp_btn")
                            ) {
                                Text("+5°", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(
                                onClick = {
                                    viewModel.adjustTemperature(increase = false)
                                    if (isMixed) { viewModel.mixLabChemicals() }
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .testTag("decrease_temp_btn")
                            ) {
                                Text("-5°", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Simulated Animated Beaker Panel
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("beaker_simulation_panel")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp)
            ) {
                // Beaker Canvas container
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    if (isMixed && labResult != null) {
                        AnimatedBeakerCanvas(result = labResult!!, waterVolume = waterVolume, tempC = tempValueC)
                    } else {
                        // Empty/unmixed beaker layout
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Beaker is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 13.sp)
                            Text("Press the mix button to initiate reaction.", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), fontSize = 11.sp)
                        }
                    }
                }

                // Lab report analysis details
                if (isMixed && labResult != null) {
                    val res = labResult!!
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Real-time Lab Analysis Output",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Thermodynamic & pH dial gauges
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Temperature gauge
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Thermostat, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text("Thermodynamics", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                    Text(res.temperatureChangeDesc, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        // pH readouts
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(pHToColor(res.phValue), CircleShape)
                                ) {
                                    Text(
                                        text = res.phValue.toInt().toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (res.phValue in 5f..9f) Color.Black else Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                 Column {
                                    Text("pH Level Metrics", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                    Text("${res.phValue} (${pHToLabel(res.phValue)})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Chemical reaction summary
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text("Active Reaction Equation:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        Text(
                            text = res.reactionEquation,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(res.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f), lineHeight = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (res.stoichiometricBreakdown.isNotEmpty()) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth().testTag("stoichiometric_breakdown_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Science,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Stoichiometry & Yield Report",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = res.stoichiometricBreakdown,
                                    fontSize = 11.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Physical observation notes
                    Column(
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text("Empirical Observations:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(6.dp))
                        res.observations.forEach { note ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(vertical = 3.dp)
                            ) {
                                Text("🧪 ", fontSize = 11.sp)
                                Text(note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedBeakerCanvas(result: ChemistrySolvers.LabReactionResult, waterVolume: Int, tempC: Float) {
    // 1. Fluid rise animation
    val fillOffset = remember { Animatable(0f) }

    val isFrozen = tempC <= 0f

    // 2. Wave looping transition (only animated if not frozen)
    val waveTransition = rememberInfiniteTransition(label = "Waves")
    val waveOffset by if (!isFrozen) {
        waveTransition.animateFloat(
            initialValue = 0f,
            targetValue = 2f * Math.PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(2500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "Wave Offset"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    // 3. Float properties for precipitate falling or bubble floating
    val randomParticles = remember(result) {
        List(40) {
            Offset(
                x = (0.2f + 0.6f * kotlin.random.Random.nextFloat()), // normalized x in beaker core
                y = kotlin.random.Random.nextFloat() // normalized y
            )
        }
    }

    val maxFillFraction = (waterVolume.toFloat() / 500f).coerceIn(0.0f, 0.9f)
    // Trigger rise on composition and when water volume shifts
    LaunchedEffect(result, waterVolume) {
        if (waterVolume == 0) {
            fillOffset.animateTo(0.0f, tween(600))
        } else {
            fillOffset.animateTo(
                targetValue = maxFillFraction,
                animationSpec = tween(800, easing = EaseOutCubic)
            )
        }
    }

    Canvas(
        modifier = Modifier
            .size(width = 180.dp, height = 220.dp)
            .testTag("beaker_animated_canvas")
    ) {
        val beakerWidth = size.width * 0.7f
        val beakerHeight = size.height * 0.8f
        val startX = (size.width - beakerWidth) / 2
        val startY = (size.height - beakerHeight) * 0.6f

        val liquidLevelY = (startY + beakerHeight) - (beakerHeight * fillOffset.value)

        // A. Draw chemical solution (Liquid)
        if (fillOffset.value > 0.02f) {
            val liquidPath = Path().apply {
                moveTo(startX, startY + beakerHeight)
                lineTo(startX, liquidLevelY)

                // Render dynamic Sine wave along liquid surface
                val steps = 40
                for (i in 0..steps) {
                    val stepX = startX + (beakerWidth * (i.toFloat() / steps))
                    // Waves only loop once filled completely
                    val waveAmp = if (fillOffset.value >= 0.6f) 4.dp.toPx() else 0f
                    val sY = liquidLevelY + sin(waveOffset + (i.toFloat() / steps) * 4f * Math.PI).toFloat() * waveAmp
                    lineTo(stepX, sY)
                }

                lineTo(startX + beakerWidth, startY + beakerHeight)
                close()
            }

            // Draw filled colored liquid
            drawPath(
                path = liquidPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(result.colorHex).copy(alpha = 0.8f),
                        Color(result.colorHex).copy(alpha = 0.5f)
                    )
                )
            )

            // B. Draw reaction-specific visual particles inside fluid
            val liquidStartMaxY = startY + beakerHeight
            val liquidCurrentLevelY = liquidLevelY

            randomParticles.forEach { particle ->
                val pX = startX + (beakerWidth * particle.x)
                // Normalize and clamp between current liquid top line and bottom beaker floor
                val pY = liquidCurrentLevelY + (liquidStartMaxY - liquidCurrentLevelY) * particle.y

                when {
                    // Gas bubbles floating up
                    result.hasBubbles -> {
                        // Bubbles rise to surface: animate offset upwards using the wave offset
                        val animatedY = pY - (waveOffset * 10f) % (liquidStartMaxY - liquidCurrentLevelY)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.45f),
                            radius = 2.5.dp.toPx(),
                            center = Offset(pX, animatedY),
                            style = Stroke(width = 0.8.dp.toPx())
                        )
                    }

                    // Golden precipitate falling down (or floating sloshily)
                    result.hasPrecipitate && result.precipitateName.contains("PbI2") -> {
                        // Flakes float around bottom standard: drift them side to side
                        val animX = pX + sin(waveOffset + pY / 10f) * 4f
                        drawCircle(
                            color = Color(0xFFFFD700).copy(alpha = 0.85f), // glowing golden flake
                            radius = 2.dp.toPx(),
                            center = Offset(animX, pY)
                        )
                    }

                    // Gelatinous blue precipitate (Copper Hydroxide)
                    result.hasPrecipitate && result.precipitateName.contains("Cu(OH)2") -> {
                        // Render blue gelatinous misty blobs at beaker bottom
                        if (particle.y > 0.45f) { // bottom heavy
                            drawCircle(
                                color = Color(0xFF0369A1).copy(alpha = 0.7f), // deep slate blue blob
                                radius = (4 + particle.x * 6).dp.toPx(),
                                center = Offset(pX, pY)
                            )
                        }
                    }
                }
            }
        }

        // C. Draw glass beaker frames (over top of liquid)
        val beakerPath = Path().apply {
            moveTo(startX, startY) // top-left rim
            lineTo(startX, startY + beakerHeight - 12.dp.toPx())
            // bottom-left rounded corner
            quadraticTo(
                startX, startY + beakerHeight,
                startX + 12.dp.toPx(), startY + beakerHeight
            )
            lineTo(startX + beakerWidth - 12.dp.toPx(), startY + beakerHeight)
            // bottom-right rounded corner
            quadraticTo(
                startX + beakerWidth, startY + beakerHeight,
                startX + beakerWidth, startY + beakerHeight - 12.dp.toPx()
            )
            lineTo(startX + beakerWidth, startY) // top-right rim
        }

        // Draw beaker silhouette lining
        drawPath(
            path = beakerPath,
            color = Color.White.copy(alpha = 0.6f),
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw glass rim lips
        drawOval(
            color = Color.White.copy(alpha = 0.6f),
            topLeft = Offset(startX - 4.dp.toPx(), startY - 2.dp.toPx()),
            size = Size(beakerWidth + 8.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 2.0.dp.toPx())
        )

        // D. Draw measuring metrics (ticks on beaker side)
        for (f in 1..4) {
            val tickY = (startY + beakerHeight) - (beakerHeight * (f.toFloat() / 5f))
            // draw tick line
            drawLine(
                color = Color.White.copy(alpha = 0.4f),
                start = Offset(startX + 4.dp.toPx(), tickY),
                end = Offset(startX + 16.dp.toPx(), tickY),
                strokeWidth = 1.5.dp.toPx()
            )
        }
    }
}

// Helpers
fun getMolarMassHelper(chem: String): Double {
    return when (chem) {
        "HCl" -> 36.46
        "NaOH" -> 39.997
        "KI" -> 166.0
        "Pb(NO3)2" -> 331.2
        "CH3COOH" -> 60.05
        "NaHCO3" -> 84.007
        "CuSO4" -> 159.61
        else -> 1.0
    }
}

fun chemInShorthand(chem: String): String {
    return when (chem) {
        "Pb(NO3)2" -> "Pb(NO₃)₂"
        "NaHCO3" -> "NaHCO₃"
        else -> chem
    }
}

fun pHToColor(ph: Float): Color {
    return when {
        ph < 3f -> Color(0xFFEF4444) // Hot acid red
        ph < 6f -> Color(0xFFF97316) // soft orange
        ph < 8f -> Color(0xFF22C55E) // water neutral green
        ph < 11f -> Color(0xFF06B6D4) // soft base cyan
        else -> Color(0xFFBA68C8) // strong base magenta/purple
    }
}

fun pHToLabel(ph: Float): String {
    return when {
         ph < 3f -> "Strongly Acidic"
         ph < 6f -> "Weakly Acidic"
         ph < 8f -> "Neutral pH"
         ph < 11f -> "Mildly Alkaline"
         else -> "Strongly Alkaline"
    }
}
