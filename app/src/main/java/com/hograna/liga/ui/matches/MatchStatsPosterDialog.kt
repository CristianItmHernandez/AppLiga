package com.hograna.liga.ui.matches

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.hograna.liga.R
import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.domain.model.MatchPosterBackground
import com.hograna.liga.ui.theme.Background
import com.hograna.liga.ui.theme.GreenNeon
import com.hograna.liga.ui.theme.Surface as AppSurface
import com.hograna.liga.ui.theme.TextPrimary
import com.hograna.liga.ui.theme.TextSecondary

@Composable
fun MatchStatsPosterDialog(
    match: MatchEntity,
    viewModel: MatchesViewModel,
    onDismiss: () -> Unit,
    onShare: (backgroundUri: Uri?, background: MatchPosterBackground) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val initialSaved = match.customPosterBgUri
    val initialPreset = when {
        initialSaved == "preset:CHAMPIONS" -> MatchPosterBackground.CHAMPIONS
        initialSaved == "preset:STADIUM" -> MatchPosterBackground.STADIUM
        else -> uiState.defaultPosterPreset
    }
    val initialCustomUri = when {
        !initialSaved.isNullOrBlank() && !initialSaved.startsWith("preset:") -> Uri.parse(initialSaved)
        initialSaved == null && !uiState.defaultPosterBgUri.isNullOrBlank() ->
            Uri.parse(uiState.defaultPosterBgUri)
        else -> null
    }

    var selectedBackground by remember(match.id, initialPreset) {
        mutableStateOf(initialPreset)
    }
    var selectedBackgroundUri by remember(match.id, initialCustomUri) {
        mutableStateOf(initialCustomUri)
    }
    var showBackgroundMenu by remember { mutableStateOf(false) }

    val events by remember(match.id) {
        viewModel.playerEvents(match.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val homeTeam = viewModel.teamById(match.homeTeamId)
    val awayTeam = viewModel.teamById(match.awayTeamId)
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedBackgroundUri = it
            viewModel.saveMatchPosterBackground(match.id, it, selectedBackground)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(20.dp),
            color = AppSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "La liga Alfa Bravo · Partido",
                        color = TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSecondary)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 420.dp, max = 560.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        when {
                            selectedBackgroundUri != null -> {
                                AsyncImage(
                                    model = selectedBackgroundUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            selectedBackground == MatchPosterBackground.STADIUM -> {
                                Image(
                                    painter = painterResource(R.drawable.bg_default_match_poster),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(backgroundBrush(selectedBackground))
                                )
                            }
                        }
                        ShareableMatchCard(
                            match = match,
                            homeTeam = homeTeam,
                            awayTeam = awayTeam,
                            events = events,
                            backgroundColor = Color.Transparent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { showBackgroundMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = AppSurface)
                        ) {
                            Text("Cambiar fondo", color = GreenNeon)
                        }
                        DropdownMenu(
                            expanded = showBackgroundMenu,
                            onDismissRequest = { showBackgroundMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Estadio (predeterminado)") },
                                onClick = {
                                    selectedBackground = MatchPosterBackground.STADIUM
                                    selectedBackgroundUri = null
                                    showBackgroundMenu = false
                                    viewModel.saveMatchPosterBackground(
                                        match.id,
                                        null,
                                        MatchPosterBackground.STADIUM
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Champions") },
                                onClick = {
                                    selectedBackground = MatchPosterBackground.CHAMPIONS
                                    selectedBackgroundUri = null
                                    showBackgroundMenu = false
                                    viewModel.saveMatchPosterBackground(
                                        match.id,
                                        null,
                                        MatchPosterBackground.CHAMPIONS
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Elegir imagen de galería") },
                                onClick = {
                                    showBackgroundMenu = false
                                    imagePicker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                }
                            )
                        }
                    }
                    Button(
                        onClick = { onShare(selectedBackgroundUri, selectedBackground) },
                        enabled = match.status == "COMPLETED",
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenNeon)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Background)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compartir", color = Background)
                    }
                }
            }
        }
    }
}

private fun backgroundBrush(background: MatchPosterBackground): Brush = when (background) {
    MatchPosterBackground.STADIUM -> Brush.verticalGradient(
        listOf(Color(0xFF0B1020), Color(0xFF1E293B), Color(0xFF070B14))
    )
    MatchPosterBackground.CHAMPIONS -> Brush.linearGradient(
        listOf(Color(0xFF081B4B), Color(0xFF173B75), Color(0xFF101631))
    )
}
