package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.data.ProjectEntity
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.StudioDarkObsidian
import com.example.ui.theme.StudioCardSurface
import com.example.ui.theme.StudioPrimaryNeonCyan
import com.example.ui.theme.StudioSecondaryNeonViolet
import com.example.ui.theme.StudioTertiaryNeonPink
import com.example.ui.theme.StudioTextCrisp
import com.example.ui.theme.StudioTextMuted
import com.example.ui.theme.StudioGridLine
import com.example.ui.theme.StudioAccentOrange
import com.example.ui.theme.StudioLightPurpleBanner
import com.example.ui.theme.StudioDarkPurpleText
import com.example.viewmodel.StudioViewModel
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainStudioContainer()
            }
        }
    }
}

@Composable
fun MainStudioContainer() {
    val context = LocalContext.current
    val viewModel: StudioViewModel = viewModel()
    
    // Permission launcher for audio record
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "Microphone access enabled for AI vocal recording!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Using premium simulated wave matching mode.", Toast.LENGTH_SHORT).show()
        }
    }

    // Active screen navigation tier
    var activeTab by remember { mutableStateOf("home") }

    // Admin privileges model
    var isAdminMode by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioDarkObsidian)
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TopStudioAppBar(
                activeTitle = viewModel.activeTitle,
                activeGenre = viewModel.activeGenre,
                activeLang = viewModel.activeLanguage,
                activePrompt = viewModel.activePrompt,
                isAdminMode = isAdminMode,
                onToggleAdmin = { isAdminMode = !isAdminMode },
                onResetClick = {
                    viewModel.resetToNew()
                    Toast.makeText(context, "Cleared Workstation. New Track Ready!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(StudioDarkObsidian)
        ) {
            // High-fidelity sidebar navigation for tablet layout & comfortable touch targets
            SidebarNavigationRail(
                activeTab = activeTab,
                onTabSelect = { activeTab = it },
                isAdminMode = isAdminMode,
                modifier = Modifier.width(90.dp)
            )

            // Content Container with fade transitions
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .background(StudioDarkObsidian)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                when (activeTab) {
                    "home" -> HomeScreen(viewModel, onNavigateToStudio = { activeTab = "studio" }, onNavigateToAi = { activeTab = "ai_gen" })
                    "studio" -> MusicStudioScreen(
                        viewModel = viewModel,
                        hasAudioPermission = hasAudioPermission,
                        onRequestPermission = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                    )
                    "ai_gen" -> AiGeneratorScreen(viewModel)
                    "projects" -> MyProjectsScreen(viewModel)
                    "library" -> MusicLibraryScreen(viewModel)
                    "analytics" -> AnalyticsSocialScreen(viewModel)
                    "settings" -> SettingsAdminScreen(viewModel, isAdminMode)
                }
            }
        }
    }
}

@Composable
fun TopStudioAppBar(
    activeTitle: String,
    activeGenre: String,
    activeLang: String,
    activePrompt: String,
    isAdminMode: Boolean,
    onToggleAdmin: () -> Unit,
    onResetClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioDarkObsidian)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Elegant brand title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(StudioPrimaryNeonCyan, StudioSecondaryNeonViolet)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Z",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        "MNYARU Z",
                        color = StudioTextCrisp,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.testTag("app_title")
                    )
                    Text(
                        "Professional AI Music Studio",
                        color = StudioPrimaryNeonCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Central project status panel
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(StudioLightPurpleBanner)
                    .border(1.dp, Color(0xFFD0BCFF), RoundedCornerShape(30.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = "Active project",
                    tint = StudioDarkPurpleText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$activeTitle [$activeGenre - $activeLang]",
                    color = StudioDarkPurpleText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 180.dp)
                )
            }

            // Quick workstation management buttons
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Admin Toggle Accent
                IconButton(
                    onClick = onToggleAdmin,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin View Toggle",
                        tint = if (isAdminMode) StudioTertiaryNeonPink else StudioTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Button(
                    onClick = onResetClick,
                    colors = ButtonDefaults.buttonColors(containerColor = StudioLightPurpleBanner),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "New workspace", tint = StudioDarkPurpleText, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("NEW", color = StudioDarkPurpleText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        // Subtle divider separating workstation header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(StudioGridLine)
        )
    }
}

// Side Navigation Rail component
@Composable
fun SidebarNavigationRail(
    activeTab: String,
    onTabSelect: (String) -> Unit,
    isAdminMode: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(Color(0xFFF3F3FA))
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val x = size.width - strokeWidth / 2
                drawLine(
                    brush = Brush.verticalGradient(listOf(StudioGridLine, Color.Transparent)),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokeWidth
                )
            }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                NavigationItem("home", "Home", Icons.Default.Home),
                NavigationItem("studio", "Session", Icons.Default.GraphicEq),
                NavigationItem("ai_gen", "AI Studio", Icons.Default.AutoAwesome),
                NavigationItem("projects", "Saved", Icons.Default.Folder),
                NavigationItem("library", "Library", Icons.Default.LibraryMusic),
                NavigationItem("analytics", "Social", Icons.Default.People)
            )

            tabs.forEach { item ->
                SidebarButton(
                    item = item,
                    isActive = activeTab == item.id,
                    onClick = { onTabSelect(item.id) }
                )
            }
        }

        // Settings / Bottom item
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (isAdminMode) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(StudioTertiaryNeonPink)
                )
            }
            SidebarButton(
                item = NavigationItem("settings", "Settings", Icons.Default.Settings),
                isActive = activeTab == "settings",
                onClick = { onTabSelect("settings") }
            )
        }
    }
}

@Composable
fun SidebarButton(
    item: NavigationItem,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val activeColor = StudioPrimaryNeonCyan
    val inactiveColor = StudioTextMuted
    val activeBgColor = StudioLightPurpleBanner

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .testTag(item.id + "_tab")
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isActive) activeBgColor else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = if (isActive) StudioDarkPurpleText else inactiveColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.label,
            color = if (isActive) StudioTextCrisp else inactiveColor,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

data class NavigationItem(val id: String, val label: String, val icon: ImageVector)

// --- SCREEN 1: HOME SCREEN ---
@Composable
fun HomeScreen(
    viewModel: StudioViewModel,
    onNavigateToStudio: () -> Unit,
    onNavigateToAi: () -> Unit
) {
    val context = LocalContext.current
    var quickPromptText by remember { mutableStateOf("") }
    val projectsList by viewModel.allProjects.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome & Premium Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(StudioLightPurpleBanner)
                    .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        "Unda Muziki sasa.",
                        color = StudioDarkPurpleText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp
                    )
                    Text(
                        "Create music instantly.",
                        color = StudioPrimaryNeonCyan,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Deploy cutting-edge artificial intelligence to compose, record, synthesize vocals, and auto-master songs in Swahili & English concurrently.",
                        color = StudioDarkPurpleText.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onNavigateToStudio,
                            colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryNeonCyan, contentColor = Color.White),
                            shape = RoundedCornerShape(24.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Open Multi-Track Studio", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        OutlinedButton(
                            onClick = onNavigateToAi,
                            border = BorderStroke(1.dp, StudioPrimaryNeonCyan),
                            shape = RoundedCornerShape(24.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Text("Full AI Song Generator", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Create Prompt Bar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "AI QUICK CREATE",
                        color = StudioPrimaryNeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Describe your song concept to generate studio presets & lyrics instantly:",
                        color = StudioTextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = quickPromptText,
                            onValueChange = { quickPromptText = it },
                            placeholder = { Text("E.g., Sweet Amapiano anthem about late night beach in Dar Es Salaam...", color = Color.Gray, fontSize = 12.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = StudioTextCrisp,
                                unfocusedTextColor = StudioTextCrisp,
                                focusedBorderColor = StudioPrimaryNeonCyan,
                                unfocusedBorderColor = StudioGridLine
                            ),
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (quickPromptText.trim().isNotEmpty()) {
                                    viewModel.activePrompt = quickPromptText
                                    viewModel.composeFullAISong()
                                    Toast.makeText(context, "AI Studio composing initiated!", Toast.LENGTH_SHORT).show()
                                    onNavigateToAi()
                                } else {
                                    Toast.makeText(context, "Please enter a visual description first.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioSecondaryNeonViolet),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Recent Projects list
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "RECENT PROJECTS",
                    color = StudioTextCrisp,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    "See All",
                    color = StudioPrimaryNeonCyan,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { onNavigateToStudio() }
                )
            }
        }

        if (projectsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE8DEF8))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Folder, contentDescription = "", tint = StudioTextMuted, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("No projects yet. Compose using the Generator!", color = StudioTextMuted, fontSize = 11.sp)
                    }
                }
            }
        } else {
            items(projectsList.take(3)) { project ->
                RecentProjectRow(project, onSelect = { viewModel.loadProject(project); onNavigateToStudio() })
            }
        }

        // Trending Beats and Genres Card Row
        item {
            Text(
                "TRENDING INSTRUMENTALS & BEATS",
                color = StudioTextCrisp,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                TrendingBeatCard("Bongo Singeli Loop", "140 BPM - Energized Swahili Beats", "Singeli")
                TrendingBeatCard("Amapiano Chill Vibez", "112 BPM - Sweet Logdrums", "Amapiano")
                TrendingBeatCard("Gospel Vocal Harmony", "95 BPM - Church Choir Ensemble", "Gospel")
                TrendingBeatCard("Coastal Afrobeats", "100 BPM - Afro Guitar Plucks", "Afrobeats")
            }
        }
    }
}

@Composable
fun RecentProjectRow(project: ProjectEntity, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(StudioCardSurface)
            .border(1.dp, StudioGridLine, RoundedCornerShape(8.dp))
            .clickable(onClick = onSelect)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (project.isDraft) Color(0xFFFFD8E4) else Color(0xFFEADDFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (project.isDraft) Icons.Default.Folder else Icons.Default.Check,
                    contentDescription = "",
                    tint = if (project.isDraft) StudioTertiaryNeonPink else StudioPrimaryNeonCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    project.title,
                    color = StudioTextCrisp,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${project.genre} | ${project.language} | BPM: ${project.beatTempo}",
                    color = StudioTextMuted,
                    fontSize = 10.sp
                )
            }
        }
        Icon(Icons.Default.PlayArrow, contentDescription = "Load", tint = StudioPrimaryNeonCyan, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun TrendingBeatCard(title: String, desc: String, genre: String) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(StudioCardSurface)
            .border(1.dp, StudioGridLine, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(StudioLightPurpleBanner)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(genre.uppercase(), color = StudioDarkPurpleText, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, color = StudioTextCrisp, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(desc, color = StudioTextMuted, fontSize = 9.sp, maxLines = 1)
        }
    }
}

// --- SCREEN 2: MUSIC STUDIO SCREEN & BEAT SEQUENCER ---
@Composable
fun MusicStudioScreen(
    viewModel: StudioViewModel,
    hasAudioPermission: Boolean,
    onRequestPermission: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Multi-track play controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("MASTER MULTI-TRACK MONITOR", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.toggleTrackPlayback() },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(StudioPrimaryNeonCyan)
                                    .size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (viewModel.isPlayingTrack) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play master track",
                                    tint = Color.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Vocal Synthesizer + Melodic Beat", color = StudioTextCrisp, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Progress: ${viewModel.trackProgressSec.toInt()}s / ${viewModel.trackDurationSec.toInt()}s",
                                    color = StudioTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Simulated Save Project action
                        Button(
                            onClick = {
                                viewModel.saveProject(asDraft = false)
                                Toast.makeText(context, "Completed project fully saved!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioSecondaryNeonViolet),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "", tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SAVE PROJECT", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Slider(
                        value = viewModel.trackProgressSec,
                        onValueChange = { viewModel.scrubPlayback(it) },
                        valueRange = 0f..viewModel.trackDurationSec,
                        colors = SliderDefaults.colors(
                            thumbColor = StudioPrimaryNeonCyan,
                            activeTrackColor = StudioPrimaryNeonCyan,
                            inactiveTrackColor = StudioGridLine
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Audio visualizer output drawing
                    StereoSpectrumBars(isPlaying = viewModel.isPlayingTrack)
                }
            }
        }

        // Live Mic Recording block
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("LIVE VOCAL RECORDING STUDIO", color = StudioTertiaryNeonPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    if (!hasAudioPermission) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF9DEDC))
                                .clickable(onClick = onRequestPermission)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Mic, contentDescription = "", tint = Color(0xFF410E0B))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Grant Microphone Permission to process voice inputs", color = Color(0xFF410E0B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.toggleRecording() },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (viewModel.isRecording) StudioTertiaryNeonPink else Color(0xFFEADDFF))
                                        .size(40.dp)
                                        .testTag("recording_button")
                                ) {
                                    Icon(
                                        imageVector = if (viewModel.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                        contentDescription = "Toggle Recording",
                                        tint = if (viewModel.isRecording) Color.White else StudioPrimaryNeonCyan
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        if (viewModel.isRecording) "RECORDING VOICE INPUT..." else "MIC STANDBY (48kHz WAV)",
                                        color = if (viewModel.isRecording) StudioTertiaryNeonPink else StudioTextCrisp,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("Duration: ${viewModel.recordDurationSec}s", color = StudioTextMuted, fontSize = 10.sp)
                                }
                            }
                            
                            if (viewModel.isRecording) {
                                LiveFrequencySpectrumWave()
                            }
                        }

                        // Post record indicators
                        if (viewModel.voiceClippedLines.value.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF3F3FA))
                                    .padding(8.dp)
                            ) {
                                Text("VOCAL ENHANCER PLUGINS APPLIED:", color = StudioPrimaryNeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                viewModel.voiceClippedLines.value.forEach { detail ->
                                    Text("• $detail", color = StudioTextMuted, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Drum sequencer grid (4 Rows x 16 steps)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("16-STEP BEAT SEQUENCER & DRUM KIT", color = StudioSecondaryNeonViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Real Synthesizer Sound Engine", color = StudioTextMuted, fontSize = 9.sp)
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("BPM: ${viewModel.bpm}", color = StudioTextCrisp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { viewModel.toggleSequencer() }, modifier = Modifier.testTag("play_sequencer_button")) {
                                Icon(
                                    imageVector = if (viewModel.isSequencerPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Sequencer toggle",
                                    tint = StudioPrimaryNeonCyan
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    
                    val instrumentLabels = listOf("KICK (PR0)", "SNARE (BEEP2)", "HI-HAT (BEEP)", "BASS (DTMF)")
                    
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                instrumentLabels[row],
                                color = StudioTextCrisp,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(65.dp)
                            )
                            
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                for (step in 0 until 16) {
                                    val isStepOn = viewModel.sequencerGrid[row][step]
                                    val isStepActiveNow = viewModel.currentStep == step && viewModel.isSequencerPlaying
                                    
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(20.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(
                                                when {
                                                    isStepActiveNow -> Color(0xFF1B1B1F)
                                                    isStepOn && row == 0 -> StudioPrimaryNeonCyan
                                                    isStepOn && row == 1 -> StudioSecondaryNeonViolet
                                                    isStepOn && row == 2 -> StudioTertiaryNeonPink
                                                    isStepOn -> StudioAccentOrange
                                                    else -> Color(0xFFE7E0EC)
                                                }
                                            )
                                            .border(
                                                width = if (isStepActiveNow) 1.dp else 0.5.dp,
                                                color = if (isStepActiveNow) Color(0xFF1B1B1F) else Color(0xFFCAC4D0),
                                                shape = RoundedCornerShape(3.dp)
                                            )
                                            .clickable {
                                                viewModel.sequencerGrid[row][step] = !isStepOn
                                                // Trigger audio tap ping
                                                viewModel.playSinglePadTone(row)
                                            }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("TAP DRUM PADS TO TEST SOUND INSTRUMENTS:", color = StudioTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Kick", "Snare", "HiHat", "Bass", "Chord A", "Melody", "Riser", "DJ Whistle").forEachIndexed { index, s ->
                            Button(
                                onClick = { viewModel.playSinglePadTone(index) },
                                colors = ButtonDefaults.buttonColors(containerColor = StudioLightPurpleBanner),
                                border = BorderStroke(0.5.dp, StudioGridLine),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .testTag("pad_${s.lowercase()}")
                            ) {
                                Text(s, color = StudioDarkPurpleText, fontSize = 8.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Equalizer Studio Mixing Board panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("EQUALIZER (EQ) & PROFESSIONAL AUTO-MASTERING", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LOW EQ: ${(viewModel.eqLow * 10).toInt()}", color = StudioTextCrisp, fontSize = 9.sp)
                            Slider(
                                value = viewModel.eqLow,
                                onValueChange = { viewModel.eqLow = it },
                                colors = SliderDefaults.colors(thumbColor = StudioPrimaryNeonCyan, activeTrackColor = StudioPrimaryNeonCyan),
                                modifier = Modifier.testTag("eq_low_slider")
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MID EQ: ${(viewModel.eqMid * 10).toInt()}", color = StudioTextCrisp, fontSize = 9.sp)
                            Slider(
                                value = viewModel.eqMid,
                                onValueChange = { viewModel.eqMid = it },
                                colors = SliderDefaults.colors(thumbColor = StudioSecondaryNeonViolet, activeTrackColor = StudioSecondaryNeonViolet),
                                modifier = Modifier.testTag("eq_mid_slider")
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("HIGH EQ: ${(viewModel.eqHigh * 10).toInt()}", color = StudioTextCrisp, fontSize = 9.sp)
                            Slider(
                                value = viewModel.eqHigh,
                                onValueChange = { viewModel.eqHigh = it },
                                colors = SliderDefaults.colors(thumbColor = StudioTertiaryNeonPink, activeTrackColor = StudioTertiaryNeonPink),
                                modifier = Modifier.testTag("eq_high_slider")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = viewModel.applyReverb,
                                    onCheckedChange = { viewModel.applyReverb = it },
                                    colors = CheckboxDefaults.colors(checkedColor = StudioPrimaryNeonCyan)
                                )
                                Text("Reverb", color = StudioTextCrisp, fontSize = 10.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = viewModel.applyDelay,
                                    onCheckedChange = { viewModel.applyDelay = it },
                                    colors = CheckboxDefaults.colors(checkedColor = StudioSecondaryNeonViolet)
                                )
                                Text("Delay", color = StudioTextCrisp, fontSize = 10.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = viewModel.applyAutoTune,
                                    onCheckedChange = { viewModel.applyAutoTune = it },
                                    colors = CheckboxDefaults.colors(checkedColor = StudioTertiaryNeonPink)
                                )
                                Text("Auto-Tune", color = StudioTextCrisp, fontSize = 10.sp)
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.isMastered = !viewModel.isMastered
                                if (viewModel.isMastered) {
                                    Toast.makeText(context, "AI Studio Auto-Mastering successfully finalized!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (viewModel.isMastered) StudioPrimaryNeonCyan else StudioLightPurpleBanner
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                if (viewModel.isMastered) "MASTERED ✓" else "RUN AI MASTERING",
                                color = if (viewModel.isMastered) Color.White else StudioDarkPurpleText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                              )
                        }
                    }
                }
            }
        }
    }
}

// Draw dynamic Canvas bars representing live stereo wave frequency spectrum in play state
@Composable
fun StereoSpectrumBars(isPlaying: Boolean) {
    val barHeights = remember { 
        mutableStateListOf<Int>().apply { 
            addAll(List(20) { 12 }) 
        } 
    }
    
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                delay(120)
                for (i in barHeights.indices) {
                    barHeights[i] = (20..95).random()
                }
            }
        } else {
            for (i in barHeights.indices) barHeights[i] = 12
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color(0xFFF3F3FA))
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val elementCount = barHeights.size
            val barSpacing = 4.dp.toPx()
            val totalSpacing = barSpacing * (elementCount - 1)
            val barWidth = (size.width - totalSpacing) / elementCount
            val maxHeight = size.height

            for (i in 0 until elementCount) {
                val currentPercent = barHeights[i] / 100f
                val drawHeight = maxHeight * currentPercent
                val startX = i * (barWidth + barSpacing)
                val startY = maxHeight - drawHeight

                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(StudioPrimaryNeonCyan, StudioSecondaryNeonViolet)
                    ),
                    topLeft = Offset(startX, startY),
                    size = androidx.compose.ui.geometry.Size(barWidth, drawHeight)
                )
            }
        }
    }
}

// Canvas-driven smooth sine wave for live vocal recording
@Composable
fun LiveFrequencySpectrumWave() {
    var animOffset by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            animOffset += 0.2f
            delay(16)
        }
    }

    Canvas(modifier = Modifier.size(width = 80.dp, height = 32.dp)) {
        val path = Path()
        val amplitude = size.height / 2.5f
        val centerY = size.height / 2f
        val width = size.width

        path.moveTo(0f, centerY)
        for (x in 0..width.toInt() step 2) {
            val angle = (x / width) * 2f * Math.PI + animOffset
            val y = centerY + amplitude * sin(angle).toFloat()
            path.lineTo(x.toFloat(), y)
        }

        drawPath(
            path = path,
            color = StudioTertiaryNeonPink,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

// --- SCREEN 3: AI GENERATOR SCREEN ---
@Composable
fun AiGeneratorScreen(viewModel: StudioViewModel) {
    val context = LocalContext.current
    var topicInput by remember { mutableStateOf("") }
    var moodInput by remember { mutableStateOf("Energetic") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Explanatory prompt setup
        item {
            Text(
                "AI GENERATION SUITE",
                color = StudioTextCrisp,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "Trigger structural generation utilizing Google Gemini 3.5 Flash inside active pipelines.",
                color = StudioTextMuted,
                fontSize = 11.sp
            )
        }

        // Configure parameters card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("1. CONFIGURATION PARAMETERS", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Language choice
                    Text("Select Song Language:", color = StudioTextCrisp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Swahili", "English").forEach { lang ->
                            val isSel = viewModel.activeLanguage == lang
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) StudioLightPurpleBanner else Color(0xFFF3F3FA))
                                    .border(1.dp, if (isSel) StudioPrimaryNeonCyan else StudioGridLine, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.activeLanguage = lang }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lang, color = if (isSel) StudioDarkPurpleText else StudioTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    // Genre settings
                    Text("Select Music Genre:", color = StudioTextCrisp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val genres = listOf("Bongo Flava", "Hip Hop", "Gospel", "Amapiano", "Afrobeats", "R&B", "Pop", "Singeli")
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(95.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(genres) { _, g ->
                            val isSel = viewModel.activeGenre == g
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) StudioLightPurpleBanner else Color(0xFFF3F3FA))
                                    .border(0.5.dp, if (isSel) StudioPrimaryNeonCyan else StudioGridLine, RoundedCornerShape(6.dp))
                                    .clickable { viewModel.activeGenre = g }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(g, color = if (isSel) StudioDarkPurpleText else StudioTextMuted, fontSize = 9.sp, maxLines = 1)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    // Voice Type & Emotion setup
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Select Studio Voice Type:", color = StudioTextCrisp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            val vocStyles = listOf("Male - Bongo Rap", "Female - Smooth Soprano", "Choir Gospel Vibes", "Child Melodic Soft")
                            var styleEx by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF3F3FA))
                                    .border(1.dp, StudioGridLine, RoundedCornerShape(8.dp))
                                    .clickable { styleEx = !styleEx }
                                    .padding(8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(viewModel.vocalStyle, color = StudioTextCrisp, fontSize = 11.sp, maxLines = 1)
                                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                    DropdownMenu(expanded = styleEx, onDismissRequest = { styleEx = false }) {
                                        vocStyles.forEach { v ->
                                            DropdownMenuItem(
                                                text = { Text(v) },
                                                onClick = { viewModel.vocalStyle = v; styleEx = false }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Select Vocal Emotion Accent:", color = StudioTextCrisp, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            val emotions = listOf("Energetic", "Happy", "Sad", "Romantic", "Inspirational")
                            var emoEx by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF3F3FA))
                                    .border(1.dp, StudioGridLine, RoundedCornerShape(8.dp))
                                    .clickable { emoEx = !emoEx }
                                    .padding(8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(viewModel.vocalEmotion, color = StudioTextCrisp, fontSize = 11.sp, maxLines = 1)
                                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                    DropdownMenu(expanded = emoEx, onDismissRequest = { emoEx = false }) {
                                        emotions.forEach { e ->
                                            DropdownMenuItem(
                                                text = { Text(e) },
                                                onClick = { viewModel.vocalEmotion = e; emoEx = false }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Lyric Topic generation setup
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("2. INPUT SONG TOPIC & PROMPT", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Topic / General Theme:", color = StudioTextCrisp, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        placeholder = { Text("E.g., Love story, overcoming difficulties, dance party", color = Color.Gray, fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = StudioTextCrisp,
                            unfocusedTextColor = StudioTextCrisp,
                            focusedBorderColor = StudioPrimaryNeonCyan,
                            unfocusedBorderColor = StudioGridLine
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Detailed Concept Prompt:", color = StudioTextCrisp, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = viewModel.activePrompt,
                        onValueChange = { viewModel.activePrompt = it },
                        placeholder = { Text("Describe specific instruments, emotional beats or vocal notes...", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = StudioTextCrisp,
                            unfocusedTextColor = StudioTextCrisp,
                            focusedBorderColor = StudioSecondaryNeonViolet,
                            unfocusedBorderColor = StudioGridLine
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                        modifier = Modifier.fillMaxWidth().height(70.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (topicInput.trim().isNotEmpty()) {
                                    viewModel.generateAILyrics(topicInput, moodInput)
                                } else {
                                    Toast.makeText(context, "Please write a topic theme first.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryNeonCyan),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("generate_lyrics_button")
                        ) {
                            Icon(Icons.Default.MusicNote, contentDescription = "", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Lyrics", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (viewModel.activePrompt.trim().isNotEmpty()) {
                                    viewModel.composeFullAISong()
                                } else {
                                    Toast.makeText(context, "Please write a detailed prompt.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioSecondaryNeonViolet),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("generate_song_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Compose Full Song", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // AI Generated Lyrics Board Output
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("3. GENERATED OUTPUT WORKSPACE", color = StudioTertiaryNeonPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (viewModel.aiLoadingState) {
                            CircularProgressIndicator(color = StudioPrimaryNeonCyan, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (viewModel.lastAiError != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF9DEDC))
                                .border(0.5.dp, Color(0xFFBA1A1A))
                                .padding(8.dp)
                        ) {
                            Text(
                                "AI Key Notice: ${viewModel.lastAiError}. Generated studio templates and fallen-back offline logs successfully loaded.",
                                color = Color(0xFF410E0B),
                                fontSize = 10.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF3F3FA))
                            .border(1.dp, StudioGridLine, RoundedCornerShape(8.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        if (viewModel.activeLyrics.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.MusicNote, contentDescription = "", tint = StudioTextMuted, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Workspace currently empty.", color = StudioTextMuted, fontSize = 11.sp)
                                Text("Configure parameters above to compose with AI.", color = StudioTextMuted, fontSize = 10.sp)
                            }
                        } else {
                            Text(
                                text = viewModel.activeLyrics,
                                color = StudioTextCrisp,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 4: MY PROJECTS WORKSPACE ---
@Composable
fun MyProjectsScreen(viewModel: StudioViewModel) {
    val context = LocalContext.current
    val projects = viewModel.allProjects.collectAsState().value
    val drafts = viewModel.draftProjects.collectAsState().value
    val favorites = viewModel.favoriteProjects.collectAsState().value

    var currentFilter by remember { mutableStateOf("all") }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "MY COMPOSITIONS & HIGH-RES WAV DRAWER",
            color = StudioTextCrisp,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            "Access recorded sessions and saved AI compositions stored on device.",
            color = StudioTextMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("all" to "All Projects (${projects.size})", "draft" to "Drafts (${drafts.size})", "fav" to "Favorites (${favorites.size})").forEach { (filterVal, label) ->
                val isActive = currentFilter == filterVal
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isActive) StudioPrimaryNeonCyan else Color(0xFFF3F3FA))
                        .border(1.dp, if (isActive) StudioPrimaryNeonCyan else StudioGridLine, RoundedCornerShape(20.dp))
                        .clickable { currentFilter = filterVal }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (isActive) Color.White else StudioTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val displayList = when (currentFilter) {
            "draft" -> drafts
            "fav" -> favorites
            else -> projects
        }

        if (displayList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Folder, contentDescription = "", tint = StudioTextMuted, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No projects match the active filters.", color = StudioTextMuted, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayList) { project ->
                    ProjectRowItem(
                        project = project,
                        onLoad = {
                            viewModel.loadProject(project)
                            Toast.makeText(context, "${project.title} loaded into workstation!", Toast.LENGTH_SHORT).show()
                        },
                        onDelete = {
                            viewModel.deleteProject(project)
                            Toast.makeText(context, "Project deleted.", Toast.LENGTH_SHORT).show()
                        },
                        onToggleFav = {
                            viewModel.toggleFavorite(project)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectRowItem(
    project: ProjectEntity,
    onLoad: () -> Unit,
    onDelete: () -> Unit,
    onToggleFav: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
        border = BorderStroke(1.dp, StudioGridLine),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleFav) {
                    Icon(
                        imageVector = if (project.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (project.isFavorite) StudioTertiaryNeonPink else StudioTextMuted
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            project.title,
                            color = StudioTextCrisp,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 160.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (project.isMastered) Color(0xFFE8F5E9) else Color(0xFFFFF3E0))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                if (project.isMastered) "MASTERED" else "RAW MIX",
                                color = if (project.isMastered) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        "${project.genre} | ${project.language} | BPM: ${project.beatTempo}",
                        color = StudioTextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onLoad, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Load", tint = StudioPrimaryNeonCyan)
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StudioTertiaryNeonPink)
                }
            }
        }
    }
}

// --- SCREEN 5: SOUND EFFECTS & PRESETS LIBRARY ---
@Composable
fun MusicLibraryScreen(viewModel: StudioViewModel) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "SOUND EFFECTS & LOOP TEMPLATES LIBRARY",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "Trigger nature sounds, crowd reactions, transition filters, and SFX directly into live masters.",
                color = StudioTextMuted,
                fontSize = 11.sp
            )
        }

        // Tap-to-Trigger Loops Board
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("TAP-TO-TRIGGER INSTANT SOUND EFFECTS (SFX):", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    val effects = listOf(
                        "Nature / Ocean Waves",
                        "Crowd / Arena Applause",
                        "DJ / Scratch Echo",
                        "Cinematic / Deep Riser",
                        "Transition / White Noise"
                    )

                    effects.forEach { filterName ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF3F3FA))
                                .clickable {
                                    viewModel.playSoundEffect(filterName)
                                    Toast.makeText(context, "Simulated Trigger: $filterName", Toast.LENGTH_SHORT).show()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LibraryMusic, contentDescription = "", tint = StudioSecondaryNeonViolet, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(filterName, color = StudioTextCrisp, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.PlayArrow, contentDescription = "", tint = StudioPrimaryNeonCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Sample Rate templates configuration
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("COMPOSITON TEMPLATES & PRESETS", color = StudioSecondaryNeonViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Choose generic predefined structures to populate your active lyrics and equalizer panels immediately:",
                        color = StudioTextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.activeTitle = "Serengeti Sunsets"
                                viewModel.activeGenre = "Amapiano"
                                viewModel.activeLanguage = "Swahili"
                                viewModel.bpm = 110
                                viewModel.eqHigh = 0.8f
                                viewModel.eqLow = 0.7f
                                Toast.makeText(context, "Loaded Amapiano Studio template presets!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioLightPurpleBanner),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Amapiano Kit", color = StudioPrimaryNeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.activeTitle = "Dar Rap Attack"
                                viewModel.activeGenre = "Hip Hop"
                                viewModel.activeLanguage = "English"
                                viewModel.bpm = 90
                                viewModel.eqLow = 0.8f
                                viewModel.applyAutoTune = true
                                Toast.makeText(context, "Loaded Hip-Hop studio preset!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioLightPurpleBanner),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Bongo Rap Kit", color = StudioSecondaryNeonViolet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 6: ANALYTICS & SWAHILI COMMUNITY CHALLENGES ---
@Composable
fun AnalyticsSocialScreen(viewModel: StudioViewModel) {
    val context = LocalContext.current
    var isUploadedToChallenges by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "SWAHILI COMMUNITY & MUSIC CHALLENGES",
                color = StudioTextCrisp,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "Share lyrics, vocals and mastered stems directly to artists in East Africa.",
                color = StudioTextMuted,
                fontSize = 11.sp
            )
        }

        // Active Challenges
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StudioPrimaryNeonCyan)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("LIVE CHALLENGE", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Bongo Flava Cyber Rap Challenge",
                        color = StudioTextCrisp,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "Create a full track using our 'Swahili' AI generator with theme 'Dar Es Salaam Wave'. Upload recorded vocals in male/female soft styling.",
                        color = StudioTextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            isUploadedToChallenges = true
                            Toast.makeText(context, "Project successfully uploaded to Bongo Cyber Challenge!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isUploadedToChallenges) Color(0xFFE8F5E9) else StudioSecondaryNeonViolet
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (isUploadedToChallenges) Icons.Default.Check else Icons.Default.CloudDownload,
                            contentDescription = "",
                            tint = if (isUploadedToChallenges) Color(0xFF2E7D32) else Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isUploadedToChallenges) "UPLOADED ✓" else "SUBMIT ACTIVE TRACK",
                            color = if (isUploadedToChallenges) Color(0xFF2E7D32) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // High resolution usage analytics
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("STUDIO RECORD STATISTICS & ANALYTICS", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    StatBarLine("AI Songs Created", 18, 50, StudioPrimaryNeonCyan)
                    StatBarLine("Hi-Res MP3/WAV Exports", 7, 20, StudioSecondaryNeonViolet)
                    StatBarLine("Live Mic Recording Segments", 5, 10, StudioTertiaryNeonPink)
                    StatBarLine("Auto-Mastering Pipeline runs", 12, 30, StudioAccentOrange)
                }
            }
        }
    }
}

@Composable
fun StatBarLine(label: String, count: Int, total: Int, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = StudioTextCrisp, fontSize = 11.sp)
            Text("$count / $total", color = StudioTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color(0xFFE7E0EC))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(count.toFloat() / total)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

// --- SCREEN 7: SETTINGS & EXPERT ADMIN CONTROL PANEL ---
@Composable
fun SettingsAdminScreen(viewModel: StudioViewModel, isAdminMode: Boolean) {
    val context = LocalContext.current
    var sampleRateSelection by remember { mutableStateOf("48 kHz (Studio standard)") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "AUDIO SETTINGS & SYSTEM PREFERENCES",
                color = StudioTextCrisp,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "Configure digital signal outputs, API credentials, and administrative variables.",
                color = StudioTextMuted,
                fontSize = 11.sp
            )
        }

        // Quality Audio settings
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("1. DIGITAL SIGNAL RECORD QUALITY", color = StudioPrimaryNeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Sample Rate Format:", color = StudioTextMuted, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    listOf("44.1 kHz (CD quality)", "48 kHz (Studio standard)", "96 kHz (Ultra High fidelity)").forEach { rate ->
                        val isSelected = sampleRateSelection == rate
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) StudioLightPurpleBanner else Color(0xFFF3F3FA))
                                .clickable { sampleRateSelection = rate }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rate, color = if (isSelected) StudioDarkPurpleText else StudioTextCrisp, fontSize = 11.sp)
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = "", tint = StudioDarkPurpleText, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Subscription details
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardSurface),
                border = BorderStroke(1.dp, StudioGridLine)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Active License: PRO STUDIO ACCESS", color = StudioTertiaryNeonPink, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text("Linked User: vitalismngaya@gmail.com", color = StudioTextMuted, fontSize = 10.sp)
                        Text("Subscription Status: Auto-Renewal Enabled", color = StudioTextMuted, fontSize = 9.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFD8E4))
                            .padding(6.dp)
                    ) {
                        Text("ACTIVE", color = StudioTertiaryNeonPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Administrative panel (Toggleable from the topbar index)
        if (isAdminMode) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = "", tint = StudioTertiaryNeonPink, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "ADMIN MASTER DATABASE CONTROLS",
                            color = StudioTertiaryNeonPink,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    Text("Secure administrative privileges for monitoring databases and assets.", color = StudioTextMuted, fontSize = 10.sp)
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F5)),
                    border = BorderStroke(1.dp, StudioTertiaryNeonPink)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("USER REGISTRATION LISTS", color = StudioTextCrisp, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("88 Accounts", color = StudioTertiaryNeonPink, fontSize = 11.sp)
                        }
                        Divider(color = StudioTertiaryNeonPink, modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)

                        AdminLogItem("User 'vitalis' registered on platform - PRO tier")
                        AdminLogItem("User 'mnyaru_fan' generated Singeli lyrics")
                        AdminLogItem("Flagged Content: 0 songs flagged for moderation")
                        AdminLogItem("System storage metrics: 4.8 GB audio WAV saved")

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { Toast.makeText(context, "System backup triggered recursively to server database.", Toast.LENGTH_SHORT).show() },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioTertiaryNeonPink),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Trigger Security SQL Backup", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLogItem(logText: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(StudioTertiaryNeonPink)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(logText, color = StudioTextMuted, fontSize = 10.sp)
    }
}
