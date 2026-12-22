package com.hograna.liga.ui.teams

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SheetState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.hograna.liga.R
import com.hograna.liga.data.catalog.CatalogTeam
import com.hograna.liga.data.catalog.PredefinedTeamsCatalog
import com.hograna.liga.ui.theme.Background
import com.hograna.liga.ui.theme.CardBackground
import com.hograna.liga.ui.theme.GreenNeon
import com.hograna.liga.ui.theme.Surface
import com.hograna.liga.ui.theme.SurfaceVariant
import com.hograna.liga.ui.theme.TextDisabled
import com.hograna.liga.ui.theme.TextPrimary
import com.hograna.liga.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeamModalSheet(
    onDismiss: () -> Unit,
    viewModel: AddTeamViewModel = hiltViewModel()
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var step by remember { mutableStateOf(AddTeamStep.SELECT_CLUB) }
    val tabs = listOf(
        "Champions",
        "Europa League",
        "Libertadores",
        "Liga Colombiana",
        "Liga Mexicana",
        "América",
        "Europa",
        "Asia",
        "África",
        "Personalizado"
    )

    var searchQuery by remember { mutableStateOf("") }
    var captainName by remember { mutableStateOf("") }
    var customTeamName by remember { mutableStateOf("") }
    var customCrestUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCatalogTeam by remember { mutableStateOf<CatalogTeam?>(null) }
    var pickerError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                customCrestUri = it
                pickerError = null
                customTeamName = ""
                selectedCatalogTeam = null
                step = AddTeamStep.ENTER_DETAILS
            } catch (error: SecurityException) {
                pickerError = error.message ?: "No se pudo conservar el acceso al escudo"
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (step == AddTeamStep.SELECT_CLUB) {
                    stringResource(R.string.add_team)
                } else {
                    "Datos del equipo"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (step == AddTeamStep.SELECT_CLUB) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Background,
                    contentColor = GreenNeon,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = {
                                selectedTab = index
                                searchQuery = ""
                            },
                            text = {
                                Text(
                                    label,
                                    color = if (selectedTab == index) GreenNeon else TextDisabled
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab < tabs.lastIndex) {
                    val filterSpec: Pair<String?, String?> = when (selectedTab) {
                        0 -> "UCL" to null
                        1 -> "UEL" to null
                        2 -> "LIBERTADORES" to null
                        3 -> "COLOMBIA" to null
                        4 -> "MEXICO" to null
                        5 -> null to "AMERICA"
                        6 -> null to "EUROPE"
                        7 -> null to "ASIA"
                        else -> null to "AFRICA"
                    }
                    androidx.compose.runtime.LaunchedEffect(selectedTab, searchQuery) {
                        viewModel.updateCatalogFilter(
                            league = filterSpec.first,
                            continent = filterSpec.second,
                            query = searchQuery
                        )
                    }
                    val fallbackList = when (selectedTab) {
                        0 -> PredefinedTeamsCatalog.UCL
                        1 -> PredefinedTeamsCatalog.UEL
                        2 -> PredefinedTeamsCatalog.LIBERTADORES
                        3 -> PredefinedTeamsCatalog.COLOMBIA
                        4 -> PredefinedTeamsCatalog.MEXICO
                        5 -> PredefinedTeamsCatalog.AMERICA
                        6 -> PredefinedTeamsCatalog.EUROPE
                        7 -> PredefinedTeamsCatalog.ASIA
                        else -> PredefinedTeamsCatalog.AFRICA
                    }
                    val filtered = if (uiState.catalogClubs.isNotEmpty() || searchQuery.isNotBlank()) {
                        uiState.catalogClubs
                    } else {
                        fallbackList.filter { it.name.contains(searchQuery, ignoreCase = true) }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(stringResource(R.string.search_teams), color = TextDisabled)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = textFieldColors()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.height(280.dp)) {
                        items(filtered, key = { it.name }) { catalogTeam ->
                            val alreadyAdded =
                                uiState.registeredTeamNames.contains(catalogTeam.name)
                            CatalogTeamRow(
                                team = catalogTeam,
                                isRegistered = alreadyAdded,
                                isSelected = false,
                                onClick = {
                                    if (!alreadyAdded) {
                                        selectedCatalogTeam = catalogTeam
                                        customCrestUri = null
                                        customTeamName = catalogTeam.name
                                        step = AddTeamStep.ENTER_DETAILS
                                    }
                                }
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenNeon)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Seleccionar escudo personalizado", color = Background)
                    }
                    customCrestUri?.let {
                        AsyncImage(
                            model = it,
                            contentDescription = "Escudo personalizado seleccionado",
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 12.dp)
                                .size(64.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            } else {
                val crest = selectedCatalogTeam?.crestUrl ?: customCrestUri?.toString()
                if (crest != null) {
                    AsyncImage(
                        model = crest,
                        contentDescription = "Escudo del equipo",
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(88.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = customTeamName,
                    onValueChange = { customTeamName = it },
                    label = { Text(stringResource(R.string.team_name), color = TextDisabled) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = textFieldColors()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = captainName,
                    onValueChange = { captainName = it },
                    label = { Text(stringResource(R.string.captain_name), color = TextDisabled) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    colors = textFieldColors()
                )
                Spacer(modifier = Modifier.height(12.dp))
                (pickerError ?: uiState.error)?.let { error ->
                    Text(
                        error,
                        color = Color(0xFFE74C3C),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { step = AddTeamStep.SELECT_CLUB },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariant)
                    ) {
                        Text("Atrás", color = TextPrimary)
                    }
                    Button(
                        onClick = {
                            if (customTeamName.isBlank() || captainName.isBlank()) return@Button
                            scope.launch {
                                val catalogTeam = selectedCatalogTeam
                                val result = if (catalogTeam != null) {
                                    viewModel.addTeamFromCatalog(
                                        catalogTeam = catalogTeam,
                                        captainName = captainName,
                                        teamName = customTeamName
                                    )
                                } else {
                                    viewModel.addCustomTeam(
                                        name = customTeamName,
                                        captainName = captainName,
                                        crestUri = customCrestUri?.toString().orEmpty()
                                    )
                                }
                                if (result.isFailure) {
                                    pickerError = result.exceptionOrNull()?.message
                                        ?: "No se pudo registrar el equipo"
                                    return@launch
                                }
                                sheetState.hide()
                                onDismiss()
                            }
                        },
                        enabled = customTeamName.isNotBlank() &&
                            captainName.isNotBlank() &&
                            !uiState.isLoading,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenNeon)
                    ) {
                        Text("Confirmar y agregar", color = Background, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private enum class AddTeamStep {
    SELECT_CLUB,
    ENTER_DETAILS
}

@Composable
private fun CatalogTeamRow(
    team: CatalogTeam,
    isRegistered: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isSelected -> GreenNeon.copy(alpha = 0.15f)
                    isRegistered -> SurfaceVariant.copy(alpha = 0.4f)
                    else -> Color.Transparent
                }
            )
            .clickable(enabled = !isRegistered, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = team.crestUrl,
            contentDescription = team.name,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = team.name,
            color = if (isRegistered) TextDisabled else TextPrimary,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        if (isRegistered) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = GreenNeon,
                modifier = Modifier.size(18.dp)
            )
        } else if (isSelected) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = GreenNeon,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GreenNeon,
    unfocusedBorderColor = TextDisabled,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = GreenNeon,
    focusedLabelColor = GreenNeon
)
