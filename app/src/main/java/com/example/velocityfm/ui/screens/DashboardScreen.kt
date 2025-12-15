package com.example.velocityfm.ui.screens

import com.example.velocityfm.data.model.CategoryStats
import com.example.velocityfm.util.MediaUtil
import com.example.velocityfm.util.StorageUtil
import com.example.velocityfm.data.model.StorageInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToBrowser: () -> Unit,
    onAddConnection: () -> Unit
) {
    val context = LocalContext.current
    var storageInfo by remember {
        mutableStateOf(StorageInfo("0", "0", 0, 0L, 100L))
    }
    var categoryStats by remember { mutableStateOf(CategoryStats()) }
    LaunchedEffect(Unit) {
        storageInfo = StorageUtil.getOptimizedStorageStatus(context)

        try {
            categoryStats = MediaUtil.getMediaStats(context)
        } catch (e: SecurityException) {
            // Permissions not granted yet - ignore or show 0
        }
    }
        LazyColumn (modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)

        ) {

            item {
                StorageHeader(info = storageInfo)
            }

            item {
                Text("Quick Access", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            item { QuickAccessGrid(stats = categoryStats) }

            item {
                Text(
                    text = "Your Connections",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                ConnectionCard(
                    name = "Gaming PC",
                    ip = "192.168.1.5",
                    iconColor = Color(0xFF6200EE), // Custom color
                    onClick = onNavigateToBrowser
                )
            }
            item {
                ConnectionCard(
                    name = "Home NAS",
                    ip = "192.168.1.200",
                    iconColor = Color(0xFF03DAC5),
                    onClick = { /* TODO */ }
                )
            }
        }

}



@Composable
fun StorageHeader(info: StorageInfo) {
    Card(
        modifier = Modifier.fillMaxWidth().height(140.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Internal Storage", style = MaterialTheme.typography.labelLarge)
                    Text("${info.usedGb} used", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("of ${info.totalGb}", style = MaterialTheme.typography.bodySmall)
                }
                Box(
                    modifier = Modifier.size(50.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${info.percent}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            LinearProgressIndicator(
                progress = {
                    if (info.totalFloat > 0) info.usedFloat.toFloat() / info.totalFloat.toFloat() else 0f
                },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.background
            )
        }
    }
}

@Composable
fun ConnectionCard(name: String, ip: String, iconColor: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Flat style
        modifier = Modifier.fillMaxWidth().wrapContentHeight()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = iconColor)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Info
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(text = ip, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
    }
}

@Composable
fun QuickAccessGrid(stats: CategoryStats) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CategoryItem(
                name = "Images",
                count = stats.imageSize,
                icon = Icons.Default.Image,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            CategoryItem(
                name = "Videos",
                count = stats.videoSize,
                icon = Icons.Default.Movie,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CategoryItem(
                name = "Audio",
                count = stats.audioSize,
                icon = Icons.Default.MusicNote,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            CategoryItem(
                name = "Docs",
                count = stats.docSize,
                icon = Icons.Default.Description,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CategoryItem(
                name = "Apps",
                count = "12 apps",
                icon = Icons.Default.Apps,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            CategoryItem(
                name = "Downloads",
                count = "8 Files",
                icon = Icons.Default.Download,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CategoryItem(
    name: String,
    count: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .height(80.dp)
            .clickable{ /* TODO: Navigate to category */ }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colorful Icon Circle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.1f)), // Light pastel background
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = name, tint = color)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text
            Column(verticalArrangement = Arrangement.Center) {
                Text(text = name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(text = count, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}
