package com.example.tripplan.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tripplan.ui.theme.*

// =====================================================
// DATA: what a "destination" is, and our list of them
// =====================================================

data class Destination(
    val name: String,
    val country: String,
    val category: String,
    val emoji: String,
    val rating: Double,
    val startColor: Color,   // top color of the card
    val endColor: Color      // bottom color of the card
)

val popularDestinations = listOf(
    Destination("Maldives", "Maldives", "Beach", "🏝️", 4.9, Color(0xFF4FC3F7), Color(0xFF0277BD)),
    Destination("Santorini", "Greece", "Beach", "🌅", 4.8, Color(0xFF81D4FA), Color(0xFF1565C0)),
    Destination("Swiss Alps", "Switzerland", "Mountains", "🏔️", 4.7, Color(0xFF90CAF9), Color(0xFF283593)),
    Destination("Paris", "France", "City", "🗼", 4.6, Color(0xFF9FA8DA), Color(0xFF3949AB)),
    Destination("Bali", "Indonesia", "Nature", "🌴", 4.8, Color(0xFF4DD0E1), Color(0xFF00838F)),
    Destination("Eilat", "Israel", "Beach", "🐠", 4.5, Color(0xFF80DEEA), Color(0xFF0097A7)),
    Destination("New York", "USA", "City", "🗽", 4.6, Color(0xFF64B5F6), Color(0xFF0D47A1)),
    Destination("Iceland", "Iceland", "Nature", "🌋", 4.7, Color(0xFFB3E5FC), Color(0xFF01579B))
)

val categories = listOf("All", "Beach", "Mountains", "City", "Nature")

// One item in the bottom navigation bar
data class NavItem(val label: String, val icon: ImageVector)

val navItems = listOf(
    NavItem("Home", Icons.Filled.Home),
    NavItem("Trips", Icons.Filled.DateRange),
    NavItem("Map", Icons.Filled.LocationOn),
    NavItem("Profile", Icons.Filled.Person)
)

// =====================================================
// THE HOME SCREEN
// =====================================================

@Composable
fun HomeScreen(
    // These are "what happens when..." actions.
    // For now they do nothing ({}). In the Navigation step we will connect them.
    onGroupsClick: () -> Unit = {},
    onCreateTripClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onNavItemClick: (String) -> Unit = {}
) {
    // STATE: values that can change while the app is running.
    // When they change, the screen redraws automatically.
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    // Only show destinations that match the search text AND the chosen category
    val shownDestinations = popularDestinations.filter { destination ->
        val matchesSearch =
            destination.name.contains(searchText, ignoreCase = true) ||
                    destination.country.contains(searchText, ignoreCase = true)
        val matchesCategory =
            selectedCategory == "All" || destination.category == selectedCategory
        matchesSearch && matchesCategory
    }

    // Scaffold = the basic page layout (content + bottom bar)
    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { HomeBottomBar(onNavItemClick) }
    ) { innerPadding ->

        // Column = items stacked top-to-bottom. verticalScroll lets the page scroll.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            HomeHeader(
                searchText = searchText,
                onSearchChange = { newText -> searchText = newText },
                onNotificationsClick = onNotificationsClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ----- Categories -----
            SectionTitle("Categories")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    CategoryChip(
                        text = category,
                        isSelected = category == selectedCategory,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ----- Popular destinations -----
            SectionTitle("Popular Destinations")
            if (shownDestinations.isEmpty()) {
                Text(
                    text = "No destinations found 🌊",
                    color = TextGray,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(shownDestinations) { destination ->
                        DestinationCard(destination)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ----- Quick actions -----
            SectionTitle("Get Started")
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard(
                    emoji = "✈️",
                    title = "Create a Trip",
                    subtitle = "Plan your days, budget and activities",
                    backgroundColor = LightOcean,
                    onClick = onCreateTripClick
                )
                ActionCard(
                    emoji = "👥",
                    title = "Travel Communities",
                    subtitle = "Join groups and chat with travelers",
                    backgroundColor = Color(0xFFE3F6FC),
                    onClick = onGroupsClick
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// =====================================================
// SMALL PIECES (components) USED BY THE HOME SCREEN
// =====================================================

// Blue top area: greeting, bell button and search bar
@Composable
fun HomeHeader(
    searchText: String,
    onSearchChange: (String) -> Unit,
    onNotificationsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(Brush.verticalGradient(listOf(OceanBlue, DeepOcean)))
            .statusBarsPadding()          // keeps text below the phone's clock
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hello, Traveler 👋",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 16.sp
                )
                Text(
                    text = "Where to next?",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextField(
            value = searchText,
            onValueChange = onSearchChange,
            placeholder = { Text("Search destinations") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = TextDark,
                unfocusedTextColor = TextDark,
                focusedPlaceholderColor = TextGray,
                unfocusedPlaceholderColor = TextGray,
                focusedLeadingIconColor = OceanBlue,
                unfocusedLeadingIconColor = TextGray,
                cursorColor = OceanBlue
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// Bold title above each section
@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
    )
}

// A round "pill" button for a category (All, Beach, ...)
@Composable
fun CategoryChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (isSelected) Color.White else OceanBlue,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) OceanBlue else LightOcean)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 10.dp)
    )
}

// One card in the "Popular Destinations" row
@Composable
fun DestinationCard(destination: Destination) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(listOf(destination.startColor, destination.endColor))
            )
            .padding(16.dp)
    ) {
        Text(text = destination.emoji, fontSize = 48.sp)

        Spacer(modifier = Modifier.weight(1f)) // pushes the text to the bottom

        Text(
            text = destination.name,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = destination.country,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Color(0xFFFFD54F),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = destination.rating.toString(),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// A wide clickable card (used for "Create a Trip" and "Travel Communities")
@Composable
fun ActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            Text(text = emoji, fontSize = 26.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark)
            Text(text = subtitle, fontSize = 13.sp, color = TextGray)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = OceanBlue
        )
    }
}

// Bottom navigation bar: Home, Trips, Map, Profile
@Composable
fun HomeBottomBar(onNavItemClick: (String) -> Unit) {
    NavigationBar(containerColor = Color.White) {
        navItems.forEach { item ->
            NavigationBarItem(
                selected = item.label == "Home", // we are on Home, so Home is highlighted
                onClick = { onNavItemClick(item.label) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = OceanBlue,
                    selectedTextColor = OceanBlue,
                    indicatorColor = LightOcean,
                    unselectedIconColor = TextGray,
                    unselectedTextColor = TextGray
                )
            )
        }
    }
}

// =====================================================
// PREVIEW: lets you see the screen in Android Studio
// without running the emulator ("Split" or "Design" view)
// =====================================================

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    TripPlanTheme {
        HomeScreen()
    }
}