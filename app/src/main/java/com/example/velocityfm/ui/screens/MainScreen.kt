package com.example.velocityfm.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun MainScreen() {
    val pagerState = rememberPagerState(pageCount = { 3 }, initialPage = 1)
    val coroutineScope = rememberCoroutineScope()

    Scaffold(modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Box(modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 30.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                FloatingDock(selectedIndex = pagerState.currentPage,
                    onItemClick = {
                        index ->
                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
                    }
                )
            }

        }) {
        innerPadding ->
        HorizontalPager(state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { pageIndex ->
            when (pageIndex) {
                0 -> SearchScreen()
                1 -> DashboardScreen(
                    onNavigateToBrowser = { },
                    onAddConnection = { }
                )
                2 -> StorageScreen()
            }
        }
    }
}

// --- CUSTOM COMPONENT: The Pill-Shaped Dock ---
@Composable
fun FloatingDock(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    onItemClick: (Int) -> Unit
) {
    // The dark container
    Surface(
        modifier = modifier
            .height(65.dp) // Fixed height for the pill
            .width(280.dp) // Fixed width (or use fillMaxWidth(0.8f))
            .shadow(elevation = 10.dp, shape = CircleShape), // Drop shadow
        color = MaterialTheme.colorScheme.surfaceContainer, // Dark Grey like screenshot
        shape = CircleShape // Makes it a Pill / Capsule
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly // Spread icons evenly
        ) {
            DockItem(
                icon = Icons.Default.Search,
                isSelected = selectedIndex == 0,
                onClick = { onItemClick(0) }
            )
            DockItem(
                icon = Icons.Default.Home,
                isSelected = selectedIndex == 1,
                onClick = { onItemClick(1) }
            )
            DockItem(
                icon = Icons.Default.Storage, // Or List/Compass
                isSelected = selectedIndex == 2,
                onClick = { onItemClick(2) }
            )
        }
    }
}

@Composable
fun DockItem(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Helper to remove the ripple effect if you want a cleaner look
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        label = "scale"
    )
    val iconColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(60.dp) // Touch target size
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale
            )
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.weight(1f))

        val indicatorHeight by animateDpAsState(if (isSelected) 4.dp else 0.dp, label = "indicator")

        Box(
            modifier = Modifier
                .width(20.dp)
                .height(indicatorHeight)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )

        Spacer(modifier = Modifier.height(6.dp))


    }
}

// Helper for shadow since modifier.shadow is cleaner
fun Modifier.shadow(elevation: androidx.compose.ui.unit.Dp, shape: androidx.compose.ui.graphics.Shape) = this.then(
    Modifier.graphicsLayer {
        this.shadowElevation = elevation.toPx()
        this.shape = shape
        this.clip = true
    }
)