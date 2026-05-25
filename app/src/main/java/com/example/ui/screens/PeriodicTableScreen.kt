package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainViewModel
import com.example.model.ChemicalElement
import com.example.model.ElementCategory
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriodicTableScreen(viewModel: MainViewModel) {
    val elements by viewModel.filteredElements.collectAsState()
    val selectedElement by viewModel.selectedElement.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategoryFilter.collectAsState()
    val bookmarks by viewModel.bookmarkedElements.collectAsState()

    val isBookmarked = selectedElement?.let { sel ->
        bookmarks.any { it.atomicNumber == sel.atomicNumber }
    } ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // App Title & Tagline
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = "D Chemistry",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                text = "Master Chemistry. Visually & Instantly.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        // Search Bar & Filter options
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("Search by name, symbol, or atomic number...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon", tint = MaterialTheme.colorScheme.secondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("search_elements_input")
        )

        // Element Class Filters (Scrollable buttons)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { viewModel.selectedCategoryFilter.value = null },
                    label = { Text("All Groups") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.testTag("filter_all_groups")
                )
            }
            items(ElementCategory.values()) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectedCategoryFilter.value = if (isSelected) null else category },
                    label = { Text(category.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(category.colorHex),
                        selectedLabelColor = Color.Black,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, Color(category.colorHex).copy(alpha = 0.5f))
                )
            }
        }

        val horizontalScrollState = rememberScrollState()
        val coroutineScope = rememberCoroutineScope()

        // Responsive Periodic Table Grid Layout with Horizontal Scroll fallback
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Interactive Periodic Grid (Swipe left/right to view entire 18 cols)",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                ),
                modifier = Modifier.weight(1f)
            )
            
            // Quick Scroll helpers for Desktop
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            horizontalScrollState.animateScrollTo((horizontalScrollState.value - 250).coerceAtLeast(0))
                        }
                    },
                    modifier = Modifier.size(28.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape).testTag("scroll_left_btn")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Scroll Left", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            horizontalScrollState.animateScrollTo((horizontalScrollState.value + 250).coerceAtMost(horizontalScrollState.maxValue))
                        }
                    },
                    modifier = Modifier.size(28.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape).testTag("scroll_right_btn")
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Scroll Right", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Precompute standard periodic grid cells map for high-performance scrolling (O(1) lookups)
        val gridMap = remember(elements) {
            elements.associateBy { it.gridRow to it.gridCol }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(horizontalScrollState)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(12.dp)
                .testTag("periodic_grid_container")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Loop over Row 1 to Row 10 (Lanthanides/Actinides are on Row 9 & 10)
                for (row in 1..10) {
                    // spacer row before Lanthanides (Row 9)
                    if (row == 8) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (col in 1..18) {
                            val element = gridMap[row to col]
                            if (element != null) {
                                val isSelected = selectedElement?.atomicNumber == element.atomicNumber
                                val isBookmarkedElement = bookmarks.any { it.atomicNumber == element.atomicNumber }

                                ElementGridCell(
                                    element = element,
                                    isSelected = isSelected,
                                    isBookmarked = isBookmarkedElement,
                                    onClick = { viewModel.selectElement(element) }
                                )
                            } else {
                                // Empty spacer cell
                                Spacer(modifier = Modifier.size(width = 44.dp, height = 48.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Element Inspector Details Panel with Bohr Canvas
        AnimatedVisibility(
            visible = selectedElement != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            selectedElement?.let { element ->
                val isDark = isSystemInDarkTheme()
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, Color(element.category.colorHex).copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("element_inspector_panel")
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        // Title row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Element square
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(
                                        if (isDark) {
                                            Color(element.category.colorHex).copy(alpha = 0.25f)
                                        } else {
                                            Color(element.category.colorHex).copy(alpha = 0.85f)
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(2.dp, Color(element.category.colorHex), RoundedCornerShape(12.dp))
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = element.atomicNumber.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color.LightGray else Color(0xFF0F172A).copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = element.symbol,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isDark) Color.White else Color(0xFF0F172A)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = element.name,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = "${element.category.displayName} • ${element.phase}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isDark) {
                                            Color(element.category.colorHex)
                                        } else {
                                            Color(element.category.colorHex).copy(alpha = 0.95f) // highly readable on white
                                        },
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }

                            // Favorite Icon Button
                            IconButton(
                                onClick = { viewModel.toggleBookmark(element.atomicNumber) },
                                modifier = Modifier.testTag("bookmark_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Bookmark button",
                                    tint = if (isBookmarked) Color.Red else (if (isDark) Color.LightGray else MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Bohr Atom Simulator Visual System (Interactive Animated Canvas)
                        Text(
                            text = "3D Bohr Model Simulator",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Text(
                            text = "Orbits indicate electron shell intervals. Electron count: ${element.shells.joinToString(" • ")}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        ) {
                            BohrAtomModelCanvas(shells = element.shells, baseColor = Color(element.category.colorHex))
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // General Scientific Property Metrics
                        ScientificPropertyMetrics(element = element)

                        Spacer(modifier = Modifier.height(14.dp))

                        // Element descriptive body
                        Text(
                            text = "Educational Context",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = element.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 20.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ElementGridCell(
    element: ChemicalElement,
    isSelected: Boolean,
    isBookmarked: Boolean,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    
    // Choose beautiful standard colors with high contrast based on dark/light mode
    val backgroundColor = if (isDark) {
        if (isSelected) {
            Color(element.category.colorHex).copy(alpha = 0.85f)
        } else {
            Color(element.category.colorHex).copy(alpha = 0.35f)
        }
    } else {
        // Light mode: use highly saturated/darkened solid standard periodic table colors so they are bold and clear
        if (isSelected) {
            Color(element.category.colorHex)
        } else {
            Color(element.category.colorHex).copy(alpha = 0.80f)
        }
    }

    val labelColor = if (isDark) {
        Color.White
    } else {
        Color(0xFF0F172A) // Rich high-contrast dark charcoal
    }

    val subLabelColor = if (isDark) {
        Color.White.copy(alpha = 0.7f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.7f)
    }

    val borderColor = if (isSelected) {
        if (isDark) Color.White else Color(0xFF0F172A)
    } else {
        Color(element.category.colorHex).copy(alpha = 0.6f)
    }

    Card(
        modifier = Modifier
            .size(width = 44.dp, height = 48.dp)
            .clickable(onClick = onClick)
            .testTag("element_cell_${element.atomicNumber}"),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = borderColor
        ),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = element.atomicNumber.toString(),
                    fontSize = 8.sp,
                    color = subLabelColor,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = element.symbol,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = labelColor,
                    textAlign = TextAlign.Center
                )
            }
            if (isBookmarked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(5.dp)
                        .background(Color.Red, CircleShape)
                )
            }
        }
    }
}

@Composable
fun BohrAtomModelCanvas(
    shells: List<Int>,
    baseColor: Color
) {
    // Rotation transition for electrons
    val infiniteTransition = rememberInfiniteTransition(label = "Electron Rotation")
    val angleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Angle Rotation"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        val maxRadius = size.width.coerceAtMost(size.height) / 2 * 0.9f
        val numShells = shells.size

        // 1. Draw central atomic nucleus
        drawCircle(
            color = Color(0xFFEF4444), // Proton indicator
            radius = 12.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color(0xFF3B82F6), // Neutron indicator
            radius = 8.dp.toPx(),
            center = center - Offset(4f, 4f)
        )
        // Draw orbital shells & electrons
        shells.forEachIndexed { sIdx, electronCount ->
            // shell radius
            val radius = maxRadius * ((sIdx + 1.0f) / (numShells + 0.5f))

            // Draw circular shell orbit path
            drawCircle(
                color = baseColor.copy(alpha = 0.25f),
                radius = radius,
                center = center,
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )
            )

            // Draw electrons circulating this shell
            for (eIdx in 0 until electronCount) {
                // Spread electrons evenly across 360 degrees
                val baseAngle = (eIdx.toFloat() / electronCount.toFloat()) * 360f
                // Rotate clockwise for even shells, counter-clockwise for odd shells
                val rotAngle = if (sIdx % 2 == 0) angleRotation else -angleRotation
                val finalAngleRad = Math.toRadians((baseAngle + rotAngle).toDouble())

                // Calculate electron vector offset
                val eX = center.x + radius * cos(finalAngleRad).toFloat()
                val eY = center.y + radius * sin(finalAngleRad).toFloat()

                // Glow ring
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = 7.dp.toPx(),
                    center = Offset(eX, eY)
                )
                // Solid electron sphere
                drawCircle(
                    color = Color(0xFF22C55E), // glowing electron green
                    radius = 4.dp.toPx(),
                    center = Offset(eX, eY)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScientificPropertyMetrics(element: ChemicalElement) {
    FlowRow(
        maxItemsInEachRow = 3,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        PropertyCard(label = "Atomic Mass", value = "${element.atomicMass} u", icon = Icons.Default.Science)
        PropertyCard(label = "Melting Point", value = element.meltingPoint, icon = Icons.Default.Thermostat)
        PropertyCard(label = "Boiling Point", value = element.boilingPoint, icon = Icons.Default.Thermostat)
        PropertyCard(label = "Electronegativity", value = element.electronegativity?.toString() ?: "N/A", icon = Icons.Default.OfflineBolt)
        PropertyCard(label = "Density", value = element.density, icon = Icons.Default.MonitorWeight)
        PropertyCard(label = "Oxidation States", value = element.oxidationStates, icon = Icons.Default.Numbers)
        PropertyCard(label = "Known Isotopes", value = element.isotopes, icon = Icons.Default.Radar)
        PropertyCard(label = "Electron Config", value = element.electronConfig, icon = Icons.Default.SettingsInputComponent)
    }
}

@Composable
fun PropertyCard(label: String, value: String, icon: ImageVector) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .width(104.dp)
            .height(72.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                lineHeight = 13.sp
            )
        }
    }
}
