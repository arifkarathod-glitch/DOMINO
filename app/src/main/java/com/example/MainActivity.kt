package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import android.content.Context
import android.widget.Toast
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

                // Initialize Repository and Database
        val database = GameDatabase.getDatabase(this)
        val repository = GameRepository(database.gameDao(), database.playerDao())

        setContent {
            MyApplicationTheme {
                // Instantiating the ViewModel directly inside the theme wrapper
                val viewModel: GameViewModel by viewModels {
                     GameViewModelFactory(application, repository)
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun DominoIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val width = size.width
            val height = size.height
            
            // Draw tile border / fill
            drawRoundRect(
                color = Color.White,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            
            // Draw center horizontal dividing line
            drawLine(
                color = Color(0xFF6750A4),
                start = Offset(0f, height / 2),
                end = Offset(width, height / 2),
                strokeWidth = 1.5.dp.toPx()
            )
            
            // Draw dots: Top section (3 dots)
            drawCircle(color = Color(0xFF6750A4), radius = 1.5.dp.toPx(), center = Offset(width / 4, height / 6))
            drawCircle(color = Color(0xFF6750A4), radius = 1.5.dp.toPx(), center = Offset(width / 2, height / 4))
            drawCircle(color = Color(0xFF6750A4), radius = 1.5.dp.toPx(), center = Offset(3 * width / 4, 3 * height / 10))
            
            // Draw dots: Bottom section (4 dots)
            drawCircle(color = Color(0xFF6750A4), radius = 1.5.dp.toPx(), center = Offset(width / 4, 2 * height / 3))
            drawCircle(color = Color(0xFF6750A4), radius = 1.5.dp.toPx(), center = Offset(3 * width / 4, 2 * height / 3))
            drawCircle(color = Color(0xFF6750A4), radius = 1.5.dp.toPx(), center = Offset(width / 4, 5 * height / 6))
            drawCircle(color = Color(0xFF6750A4), radius = 1.5.dp.toPx(), center = Offset(3 * width / 4, 5 * height / 6))
        }
    }
}

@Composable
fun getAvatarPainter(avatarPath: String): androidx.compose.ui.graphics.painter.Painter {
    val context = LocalContext.current
    return when (avatarPath) {
        "avatar_king_pic" -> painterResource(id = R.drawable.avatar_king_pic)
        "avatar_queen_pic" -> painterResource(id = R.drawable.avatar_queen_pic)
        "avatar_gamer_girl_pic" -> painterResource(id = R.drawable.avatar_gamer_girl_pic)
        "avatar_pro_player_pic" -> painterResource(id = R.drawable.avatar_pro_player_pic)
        else -> {
            if (avatarPath.startsWith("custom_camera_")) {
                val file = java.io.File(context.filesDir, avatarPath)
                if (file.exists()) {
                    val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                    if (bitmap != null) {
                        BitmapPainter(bitmap.asImageBitmap())
                    } else {
                        painterResource(id = R.drawable.avatar_king_pic)
                    }
                } else {
                    painterResource(id = R.drawable.avatar_king_pic)
                }
            } else {
                painterResource(id = R.drawable.avatar_king_pic)
            }
        }
    }
}

@Composable
fun BentoHeader(
    title: String = "KUNDAL BOYS",
    subtitle: String = "DOMINOS DR",
    onSettingsClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DominoIcon()
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
        if (onSettingsClick != null) {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: GameViewModel) {
    val currentScreen = viewModel.currentScreen
    val allGames by viewModel.allGames.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            // Only show main navigation tabs when not actively in a match
            if (currentScreen != AppScreen.LIVE_PLAY && currentScreen != AppScreen.GAME_OVER) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    tonalElevation = 8.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "New Game") },
                        label = { Text("NEW GAME") },
                        selected = currentScreen == AppScreen.SETUP,
                        onClick = { viewModel.navigateTo(AppScreen.SETUP) },
                        modifier = Modifier.testTag("nav_setup")
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "History") },
                        label = { Text("HISTORY") },
                        selected = currentScreen == AppScreen.HISTORY,
                        onClick = { viewModel.navigateTo(AppScreen.HISTORY) },
                        modifier = Modifier.testTag("nav_history")
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Star, contentDescription = "Stats") },
                        label = { Text("INSIGHTS") },
                        selected = currentScreen == AppScreen.STATS,
                        onClick = { viewModel.navigateTo(AppScreen.STATS) },
                        modifier = Modifier.testTag("nav_stats")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "ScreenTransition"
            ) { targetState ->
                when (targetState) {
                    AppScreen.SETUP -> SetupScreen(viewModel)
                    AppScreen.LIVE_PLAY -> LivePlayScreen(viewModel)
                    AppScreen.GAME_OVER -> GameOverScreen(viewModel)
                    AppScreen.HISTORY -> HistoryScreen(viewModel, allGames)
                    AppScreen.STATS -> StatsScreen(viewModel, allGames)
                }
            }
        }
    }
}

// ==========================================
// 1. SETUP SCREEN
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header
        BentoHeader(
            title = "KUNDAL BOYS",
            subtitle = "DOMINOS DR"
        )

        // Hero Card with generated Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Image(
                painter = painterResource(id = R.drawable.dominoes_banner),
                contentDescription = "Domino game logo banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Overlay gradient for gorgeous visual depth
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
            )
            // Local Malayali welcome heading
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "LET'S START, FRIENDS! 🎲",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "OFFLINE DOMINOES SCORE TRACKER",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
            }
        }

        // Configuration Card (Bento Box styled)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🎯 TARGET LIMIT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = viewModel.targetScoreInput,
                        onValueChange = { viewModel.targetScoreInput = it.filter { char -> char.isDigit() } },
                        label = { Text("WINNING POINTS TARGET") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("target_score_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Quick Score Targets chips
                    val quickScores = listOf("50", "100", "150", "200")
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            quickScores.forEach { score ->
                                FilterChip(
                                    selected = viewModel.targetScoreInput == score,
                                    onClick = { viewModel.targetScoreInput = score },
                                    label = { Text(score) }
                                )
                            }
                        }
                    }
                }
            }
        }

        val registeredPlayers by viewModel.allPlayers.collectAsState(initial = emptyList())
        
        var isCreationExpanded by remember { mutableStateOf(false) }
        var newPlayerName by remember { mutableStateOf("") }
        var selectedAvatar by remember { mutableStateOf("avatar_king_pic") }
        val avatarPics = listOf("avatar_king_pic", "avatar_queen_pic", "avatar_gamer_girl_pic", "avatar_pro_player_pic")
        val colorPresets = listOf("#FF5722", "#009688", "#3F51B5", "#FF9800", "#E91E63", "#4CAF50", "#9C27B0", "#607D8B")
        var selectedColor by remember { mutableStateOf(colorPresets[0]) }

        var editingPlayerId by remember { mutableStateOf<Long?>(null) }
        var editingPlayerName by remember { mutableStateOf("") }
        var editingSelectedAvatar by remember { mutableStateOf("avatar_king_pic") }
        var editingSelectedColor by remember { mutableStateOf(colorPresets[0]) }

        // Camera capture support state and launchers
        var isCameraForEditing by remember { mutableStateOf(false) }

        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) {
                val filename = "custom_camera_${System.currentTimeMillis()}.png"
                try {
                    context.openFileOutput(filename, Context.MODE_PRIVATE).use { fos ->
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fos)
                    }
                    if (isCameraForEditing) {
                        editingSelectedAvatar = filename
                    } else {
                        selectedAvatar = filename
                    }
                    Toast.makeText(context, "Photo captured successfully!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(context, "Failed to save photo.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                cameraLauncher.launch(null)
            } else {
                Toast.makeText(context, "Camera permission is required to take photos.", Toast.LENGTH_SHORT).show()
            }
        }

        val triggerCamera: (Boolean) -> Unit = { forEditing ->
            isCameraForEditing = forEditing
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                cameraLauncher.launch(null)
            } else {
                permissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }

        // Active Players List Selection Card (Bento Box styled)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "👥 SELECT ACTIVE PLAYERS (${viewModel.selectedPlayerIds.size} ACTIVE)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Text(
                    text = "SELECT ANY COMPANIONS WHO ARE PLAYING THE ROUND. MORE THAN 4 SUPPORTER!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (registeredPlayers.isEmpty()) {
                    Text(
                        text = "LOADING REGISTERED PLAYERS...",
                        modifier = Modifier.padding(vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        registeredPlayers.forEach { player ->
                            val isSelected = viewModel.selectedPlayerIds.contains(player.id)
                            val borderCol = Color(android.graphics.Color.parseColor(player.colorHex))
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) borderCol.copy(alpha = 0.08f) 
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) borderCol else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.togglePlayerSelection(player.id) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Image(
                                        painter = getAvatarPainter(player.avatarPath),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, borderCol, CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Column {
                                        Text(
                                            text = player.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isSelected) "PLAYING" else "IDLE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) borderCol else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            editingPlayerId = player.id
                                            editingPlayerName = player.name
                                            editingSelectedAvatar = player.avatarPath
                                            editingSelectedColor = player.colorHex
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit profile",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { viewModel.togglePlayerSelection(player.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = borderCol)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // CREATE PROFILE & EDIT PROFILE Card (Visual Designer)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (editingPlayerId != null) {
                    Text(
                        text = "📝 EDIT PLAYER PROFILE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    
                    OutlinedTextField(
                        value = editingPlayerName,
                        onValueChange = { editingPlayerName = it.take(15) },
                        label = { Text("PLAYER NAME") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text(
                        text = "PICK PICTURE AVATAR:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        avatarPics.forEach { ava ->
                            val isChg = editingSelectedAvatar == ava
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(if (isChg) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .border(
                                        width = if (isChg) 3.dp else 1.dp,
                                        color = if (isChg) MaterialTheme.colorScheme.primary else Color.LightGray,
                                        shape = CircleShape
                                    )
                                    .clickable { editingSelectedAvatar = ava },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = getAvatarPainter(ava),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        if (editingSelectedAvatar.startsWith("custom_camera_")) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .border(
                                        width = 3.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = getAvatarPainter(editingSelectedAvatar),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = CircleShape
                                )
                                .clickable { triggerCamera(true) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Take Photo",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Text(
                        text = "CHOOSE THEME COLOR:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colorPresets.forEach { col ->
                            val parsedHex = Color(android.graphics.Color.parseColor(col))
                            val isChosen = editingSelectedColor == col
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(parsedHex)
                                    .border(
                                        width = if (isChosen) 3.dp else 1.dp,
                                        color = if (isChosen) MaterialTheme.colorScheme.onSurface else Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { editingSelectedColor = col }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (editingPlayerName.isNotBlank()) {
                                    viewModel.updatePlayerProfile(
                                        id = editingPlayerId!!,
                                        name = editingPlayerName,
                                        avatar = editingSelectedAvatar,
                                        colorHex = editingSelectedColor
                                    )
                                    editingPlayerId = null
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("SAVE")
                        }

                        Button(
                            onClick = {
                                if (registeredPlayers.size > 2) {
                                    viewModel.deletePlayerProfile(editingPlayerId!!)
                                    editingPlayerId = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("DELETE")
                        }

                        OutlinedButton(
                            onClick = { editingPlayerId = null },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("CANCEL")
                        }
                    }

                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isCreationExpanded = !isCreationExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "➕ CREATE NEW PLAYER PROFILE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Expand creator",
                            modifier = Modifier.rotate(if (isCreationExpanded) 180f else 0f)
                        )
                    }

                    if (isCreationExpanded) {
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        OutlinedTextField(
                            value = newPlayerName,
                            onValueChange = { newPlayerName = it.take(15) },
                            label = { Text("PLAYER NAME") },
                            placeholder = { Text("Enter companion name...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Text(
                            text = "PICK PICTURE AVATAR:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            avatarPics.forEach { ava ->
                                val isChg = selectedAvatar == ava
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(if (isChg) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        .border(
                                            width = if (isChg) 3.dp else 1.dp,
                                            color = if (isChg) MaterialTheme.colorScheme.primary else Color.LightGray,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedAvatar = ava },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = getAvatarPainter(ava),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }

                            if (selectedAvatar.startsWith("custom_camera_")) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .border(
                                            width = 3.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = getAvatarPainter(selectedAvatar),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        shape = CircleShape
                                    )
                                    .clickable { triggerCamera(false) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Take Photo",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Text(
                            text = "CHOOSE THEME COLOR:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            colorPresets.forEach { col ->
                                val parsedHex = Color(android.graphics.Color.parseColor(col))
                                val isChosen = selectedColor == col
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(parsedHex)
                                        .border(
                                            width = if (isChosen) 3.dp else 1.dp,
                                            color = if (isChosen) MaterialTheme.colorScheme.onSurface else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColor = col }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (newPlayerName.isNotBlank()) {
                                    viewModel.addNewPlayerProfile(
                                        name = newPlayerName,
                                        avatar = selectedAvatar,
                                        colorHex = selectedColor
                                    )
                                    newPlayerName = ""
                                    isCreationExpanded = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("SAVE PLAYER PROFILE")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Start tournament CTA
        val activeGamePlayers = registeredPlayers.filter { viewModel.selectedPlayerIds.contains(it.id) }
        Button(
            onClick = { viewModel.startNewGame(activeGamePlayers) },
            enabled = activeGamePlayers.size >= 2,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_game_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(24.dp), // Bento styling
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Text(
                    text = "START GAME! ▶️",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ==========================================
// 2. LIVE GAME SCREEN
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LivePlayScreen(viewModel: GameViewModel) {
    val scrollState = rememberScrollState()

    // Determine current leaderboard ranking
    val rankedPlayers = remember(viewModel.livePlayers) {
        viewModel.livePlayers.sortedByDescending { it.score }
    }

    // Check if any player has urgent win alerts (near the win limit)
    val criticalPlayers = remember(viewModel.livePlayers, viewModel.targetScore) {
        viewModel.livePlayers.filter { (viewModel.targetScore - it.score) in 1..20 }
    }

    // Calculate Leaderboard Predictor Lead
    val leader = rankedPlayers.firstOrNull()
    val runnerUp = rankedPlayers.getOrNull(1)
    val leadingMargin = if (leader != null && runnerUp != null) {
        leader.score - runnerUp.score
    } else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header customized for live game
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BentoHeader(
                title = "KUNDAL BOYS",
                subtitle = "ACTIVE MATCH"
            )
            
            TextButton(
                onClick = { viewModel.navigateTo(AppScreen.SETUP) },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Exit game", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("EXIT MATCH")
            }
        }

        // Urgent alert notifier box with Malayalam encouragement
        if (criticalPlayers.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECE5)),
                border = BorderStroke(1.dp, Color(0xFFFF6B35).copy(alpha = 0.3f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🔥", fontSize = 28.sp)
                    Column {
                        val alertMsg = criticalPlayers.joinToString(", ") { player ->
                            "${player.name.uppercase(Locale.getDefault())} (${viewModel.targetScore - player.score} PTS LEFT)"
                        }
                        Text(
                            text = "ALMOST THERE, CLOSE TO VICTORY!",
                            color = Color(0xFFC2410C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = alertMsg,
                            color = Color(0xFFEA580C),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 1. Current Game Scoreboard (Large Bento Box)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                        )
                        Text(
                            text = "ACTIVE GAME",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    Text(
                        text = "${viewModel.targetScore} PT LIMIT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF21005D),
                        modifier = Modifier
                            .background(Color(0xFFE8DEF8), RoundedCornerShape(100.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Grid score tiles
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 2
                ) {
                    viewModel.livePlayers.forEach { player ->
                        val colorValue = remember { Color(android.graphics.Color.parseColor(player.colorHex)) }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .border(1.dp, if (viewModel.roundWinnerInput == player.name) colorValue else Color.Transparent, RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Image(
                                        painter = getAvatarPainter(player.avatarPath),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, colorValue, CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text(
                                        text = player.name.uppercase(Locale.getDefault()),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF49454F),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = player.score.toString(),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = colorValue
                                )
                            }
                        }
                    }
                }
            }
        }

                // 2. Leaderboard Predictor + Quick Stats Bento Row (Asymmetrical Grid blocks)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Leaderboard Predictor Cell (Left Box)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD0BCFF)),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Leaderboard event",
                        tint = Color(0xFF21005D),
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "LEADER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = leader?.name?.uppercase(Locale.getDefault()) ?: "N/A",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF21005D),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (leadingMargin > 0) "+$leadingMargin LEAD" else "TIED MATCH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF21005D).copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Quick Stats Cell (Right Box)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Quick Stats",
                        tint = Color(0xFF21005D),
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "ROUNDS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = viewModel.liveRounds.size.toString(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = "ROUNDS PLAYED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF21005D).copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        // Leaderboard progress bars
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "🏆 LIVE PROGRESSION BARS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                rankedPlayers.forEachIndexed { rankIndex, player ->
                    val colorValue = remember { Color(android.graphics.Color.parseColor(player.colorHex)) }
                    val progressFraction = (player.score.toFloat() / viewModel.targetScore.toFloat()).coerceIn(0f, 1f)
                    
                    val animProgress by animateFloatAsState(
                        targetValue = progressFraction,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                        label = "ProgressBarProgress"
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = when (rankIndex) {
                                        0 -> "👑"
                                        1 -> "🥈"
                                        2 -> "🥉"
                                        else -> "👤"
                                    },
                                    fontSize = 14.sp
                                )
                                Image(
                                    painter = getAvatarPainter(player.avatarPath),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, colorValue, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Text(
                                    text = player.name.uppercase(Locale.getDefault()),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${player.score} / ${viewModel.targetScore} PT",
                                fontWeight = FontWeight.Bold,
                                color = colorValue,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animProgress)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(colorValue.copy(alpha = 0.7f), colorValue)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Active Quick Score Submitting Board console (Bento Box styled)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text(
                        text = "🎲 ROUND SCORING",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ENTER POINTS SCORED BY EACH PLAYER THIS ROUND",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Points fields per player
                viewModel.livePlayers.forEach { player ->
                    val scoreColor = remember { Color(android.graphics.Color.parseColor(player.colorHex)) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (viewModel.roundWinnerInput == player.name) scoreColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.background
                        ),
                        border = BorderStroke(
                            width = 1.3.dp,
                            color = if (viewModel.roundWinnerInput == player.name) scoreColor else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Image(
                                        painter = getAvatarPainter(player.avatarPath),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, scoreColor, CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text(
                                        text = player.name.uppercase(Locale.getDefault()),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }

                                // Went Domino / Winner selector
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            viewModel.roundWinnerInput = if (viewModel.roundWinnerInput == player.name) null else player.name
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = viewModel.roundWinnerInput == player.name,
                                        onClick = {
                                            viewModel.roundWinnerInput = if (viewModel.roundWinnerInput == player.name) null else player.name
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = scoreColor)
                                    )
                                    Text(
                                        text = "WENT DOMINO! 🀁",
                                        fontSize = 12.sp,
                                        fontWeight = if (viewModel.roundWinnerInput == player.name) FontWeight.Bold else FontWeight.Normal,
                                        color = if (viewModel.roundWinnerInput == player.name) scoreColor else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Prominent full-width keyboard manual input textfield
                                OutlinedTextField(
                                    value = viewModel.roundPointsInput[player.name] ?: "",
                                    onValueChange = { input -> 
                                        viewModel.roundPointsInput[player.name] = input.filter { chars -> chars.isDigit() }
                                    },
                                    label = { Text("ADD POINTS (TYPE ARBITRARY AMOUNT)", fontSize = 12.sp) },
                                    placeholder = { Text("0") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = scoreColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = scoreColor,
                                        focusedLabelColor = scoreColor,
                                        cursorColor = scoreColor
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("player_points_input_${player.name}"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )

                                // Fast Stepper Buttons row below text field
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "QUICK ADD:",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                    
                                    val steppers = listOf(5, 10, 20)
                                    steppers.forEach { step ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { viewModel.addStepPoints(player.name, step) },
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Text(
                                                    text = "+$step",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Action buttons inside scoring board console
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.resetRoundInputs() },
                        modifier = Modifier.weight(0.4f),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("RESET")
                    }

                    Button(
                        onClick = { viewModel.submitRound() },
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("submit_round_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("SAVE ROUND", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Previous Rounds Tally summary sheet list
        if (viewModel.liveRounds.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "📜 ROUNDS HISTORY",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    viewModel.liveRounds.reversed().forEach { round ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "R${round.roundNumber}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (round.roundWinner != null) {
                                        Text(
                                            text = "🏆 WINNER: ${round.roundWinner.uppercase(Locale.getDefault())}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Show scores for each player
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    round.scores.entries.forEach { (pName, score) ->
                                        if (score > 0) {
                                            Text(
                                                text = "${pName.uppercase(Locale.getDefault())}: +$score",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ==========================================
// 3. GAME OVER SCREEN (WITH CONFETTI)
// ==========================================
@Composable
fun GameOverScreen(viewModel: GameViewModel) {
    var triggerConfetti by remember { mutableStateOf(true) }

    // Start a simple loop that paints confetti particles as decoration
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (triggerConfetti) {
            ConfettiCanvas(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Trophy illustration
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(140.dp)
                    .background(Color(0xFFFEF3C7), CircleShape)
                    .shadow(1.dp, CircleShape)
            ) {
                Text("🏆", fontSize = 72.sp, modifier = Modifier.animateContentSize())
            }

            // Big Celebrative message
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "VICTORY ACHIEVED! 👑",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFD97706)
                )
                Text(
                    text = "${viewModel.finishedWinnerName?.uppercase(Locale.getDefault())} IS THE CHAMPION!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }

            // Ranking Podiums details card (Bento Box styled)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "🏅 FINAL PLACEMENT & SCORES",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    viewModel.livePlayers.sortedByDescending { it.score }.forEachIndexed { index, player ->
                        val textCol = if (index == 0) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = when (index) {
                                        0 -> "🥇"
                                        1 -> "🥈"
                                        2 -> "🥉"
                                        else -> "👤"
                                    },
                                    fontSize = 18.sp
                                )
                                Image(
                                    painter = getAvatarPainter(player.avatarPath),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Text(
                                    text = player.name.uppercase(Locale.getDefault()),
                                    fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                                    color = textCol,
                                    fontSize = 16.sp
                                )
                            }

                            Text(
                                text = "${player.score} PT",
                                fontWeight = FontWeight.Bold,
                                color = textCol,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // Detailed match stats card compiled on-the-fly (Bento Box styled)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "⚡ MATCH INSIGHTS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    val totalRounds = viewModel.liveRounds.size
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL ROUNDS PLAYED:", fontSize = 14.sp)
                        Text(totalRounds.toString(), fontWeight = FontWeight.Bold)
                    }

                    val overallPoints = viewModel.livePlayers.sumOf { it.score }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ACCUMULATED POINTS:", fontSize = 14.sp)
                        Text(overallPoints.toString(), fontWeight = FontWeight.Bold)
                    }

                    if (totalRounds > 0) {
                        val winnerSubScores = viewModel.liveRounds.map { round -> round.scores[viewModel.finishedWinnerName] ?: 0 }
                        val highestRound = winnerSubScores.maxOrNull() ?: 0
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("WINNER'S BEST ROUND:", fontSize = 14.sp)
                            Text("+$highestRound PT", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main CTA Buttons for Rematch
            Button(
                onClick = { viewModel.startRematch() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("rematch_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Text("REPLAY MATCH! 🔄", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { viewModel.navigateTo(AppScreen.SETUP) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("SETUP NEW GAME", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// Draw simple drift-down confetti shapes
@Composable
fun ConfettiCanvas(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "ConfettiTransition")
    
    // Animate ticks to force continuous recomposition representing drift movement
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ConfettiDrift"
    )

    // Seed preset random coordinates and colors
    val particles = remember {
        List(70) {
            ConfettiParticle(
                x = Random.nextFloat(),
                yInit = Random.nextFloat() * -1f,
                speed = 0.1f + Random.nextFloat() * 0.2f,
                size = 15f + Random.nextFloat() * 20f,
                color = Color(
                    red = Random.nextFloat(),
                    green = Random.nextFloat(),
                    blue = Random.nextFloat(),
                    alpha = 0.8f
                ),
                sway = Random.nextFloat() * 10f
            )
        }
    }

    Canvas(modifier = modifier) {
        particles.forEach { p ->
            // Shift coordinates down
            val yOffset = (p.yInit + progress * p.speed) % 1.1f
            val xSway = p.x + (kotlin.math.sin(progress * 0.05) * p.sway / size.width).toFloat()
            val finalY = yOffset * size.height
            val finalX = (xSway * size.width) % size.width

            drawCircle(
                color = p.color,
                radius = p.size / 2f,
                center = Offset(finalX, finalY)
            )
        }
    }
}

data class ConfettiParticle(
    val x: Float,
    val yInit: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val sway: Float
)


// ==========================================
// 4. HISTORY SCREEN
// ==========================================
@Composable
fun HistoryScreen(viewModel: GameViewModel, games: List<GameEntity>) {
    var expandedGameId by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BentoHeader(
                title = "MATCH HISTORY",
                subtitle = "MATCH LOG CHRONICLES"
            )

            if (games.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearHistory() },
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear Entire History",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (games.isEmpty()) {
                // Friendly Empty State View (Bento Box styled)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎲", fontSize = 48.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "HISTORY IS EMPTY!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "START PLAYING MATCHES, THEY WILL BE AUTOMATICALLY SAVED HERE AFTERWARD.",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(games.size) { index ->
                        val game = games[index]
                        val sdf = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
                        val gameDate = remember { sdf.format(Date(game.endTime)) }
                        val isExpanded = expandedGameId == game.id

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedGameId = if (isExpanded) null else game.id }
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("🏆", fontSize = 18.sp)
                                        Column {
                                            Text(
                                                text = "WINNER: ${game.winnerName.uppercase(Locale.getDefault())}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = gameDate,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "TO ${game.targetScore}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        IconButton(
                                            onClick = { viewModel.deleteGame(game.id) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete Single Log",
                                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Simple inline scoreboard
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    game.players.forEach { player ->
                                        val isWinner = player.name == game.winnerName
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = player.name.uppercase(Locale.getDefault()),
                                                fontSize = 13.sp,
                                                fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isWinner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${player.score} PT",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isWinner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                // Interactive Round details dropdown inside history item
                                if (isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                            .background(
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "ROUND-BY-ROUND PROGRESSION:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        
                                        game.rounds.forEach { round ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "ROUND ${round.roundNumber} " + (round.roundWinner?.let { "(WINNER: ${it.uppercase(Locale.getDefault())})" } ?: ""),
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    round.scores.forEach { (pName, pts) ->
                                                        if (pts > 0) {
                                                            Text(
                                                                text = "${pName.uppercase(Locale.getDefault())}: +$pts",
                                                                fontSize = 11.sp,
                                                                color = MaterialTheme.colorScheme.onSurface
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
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. STATS SCREEN (OVERALL METRICS)
// ==========================================
@Composable
fun StatsScreen(viewModel: GameViewModel, games: List<GameEntity>) {
    val scrollState = rememberScrollState()

    // Aggregate statistics from history logs
    val compiledStats = remember(games) {
        val playerMap = mutableMapOf<String, PlayerStats>()

        games.forEach { game ->
            game.players.forEach { player ->
                val pName = player.name
                val stats = playerMap.getOrPut(pName) { PlayerStats(name = pName) }
                
                stats.gamesPlayed++
                if (game.winnerName == pName) {
                    stats.gamesWon++
                }
                stats.totalPoints += player.score
                if (player.score > stats.highestGameScore) {
                    stats.highestGameScore = player.score
                }
            }
        }

        playerMap.values.sortedByDescending { it.gamesWon }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BentoHeader(
            title = "KUNDAL BOYS STATS",
            subtitle = "HISTORIC PLAYER PERFORMANCE LEADERBOARD"
        )

        if (games.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📊", fontSize = 40.sp)
                    Text(
                        text = "NO METRICS LOADED YET!",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "STATS WILL AUTOMATICALLY COMPILE BASED ON GAME ARCHIVES.",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // General Insights overview cards (Bento block styled)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Tournaments card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TOTAL GAMES", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(games.size.toString(), fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Elite Player holder card
                val elitePlayer = compiledStats.firstOrNull()?.name ?: "N/A"
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                    border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ACTIVE KING 👑", fontSize = 12.sp, color = Color(0xFF21005D))
                        Text(
                            text = elitePlayer.uppercase(Locale.getDefault()),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF21005D),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // High Fidelity table cards of players statistics (Bento block styled)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "LEADERBOARD ANALYTICS",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    compiledStats.forEachIndexed { rank, pStats ->
                        val winRatio = if (pStats.gamesPlayed > 0) {
                            (pStats.gamesWon.toFloat() / pStats.gamesPlayed.toFloat() * 100f).toInt()
                        } else 0

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = when (rank) {
                                        0 -> "👑"
                                        1 -> "🥈"
                                        2 -> "🥉"
                                        else -> "●"
                                    },
                                    fontSize = 15.sp
                                )
                                Column {
                                    Text(
                                        text = pStats.name.uppercase(Locale.getDefault()),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "PLAYED: ${pStats.gamesPlayed} | WON: ${pStats.gamesWon}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$winRatio% WINRATE",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (winRatio >= 50) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "MAX: ${pStats.highestGameScore} PT",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class PlayerStats(
    val name: String,
    var gamesPlayed: Int = 0,
    var gamesWon: Int = 0,
    var totalPoints: Int = 0,
    var highestGameScore: Int = 0
)
