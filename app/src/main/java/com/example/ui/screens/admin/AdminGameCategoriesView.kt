package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.KhelGalliDataState
import com.example.model.GameMode
import com.example.ui.KhelGalliViewModel
import com.example.ui.components.artworkResFor
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

private fun inferArtworkKey(category: String, name: String): String {
    val combined = "$category $name"
    return when {
        combined.contains("clash", true) || combined.contains("cs", true) -> "cs"
        combined.contains("lone", true) || combined.contains("lw", true) -> "lw"
        else -> "br"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminGameCategoriesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    val sortedModes = remember(state.gameModes) { state.gameModes.sortedBy { it.order } }
    val homeModes = state.homeFeaturedModes

    var name by remember { mutableStateOf("") }
    var selectedHomeModeId by remember(homeModes) { mutableStateOf(homeModes.firstOrNull()?.id ?: "home_mode_1") }
    var homeModeExpanded by remember { mutableStateOf(false) }
    var imageUrl by remember { mutableStateOf("") }

    var editingMode by remember { mutableStateOf<GameMode?>(null) }
    var deletingMode by remember { mutableStateOf<GameMode?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imageUrl = uri.toString()
    }

    val selectedHomeModeLabel = homeModes.find { it.id == selectedHomeModeId }
        ?.let { "${it.titleTop} ${it.titleBottom}".trim() }
        ?: "— Select Home Mode —"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Add Game (matching Screenshot 1 in Home Page Red/White theme)
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = KgRedPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Add Game",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Name", fontSize = 13.5.sp, color = AdminTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("category_add_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = homeModeExpanded,
                    onExpandedChange = { homeModeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedHomeModeLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Home Mode") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = homeModeExpanded) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("category_add_home_mode")
                    )
                    ExposedDropdownMenu(
                        expanded = homeModeExpanded,
                        onDismissRequest = { homeModeExpanded = false },
                        containerColor = Color.White
                    ) {
                        homeModes.forEach { hm ->
                            val label = "${hm.titleTop} ${hm.titleBottom}".trim()
                            DropdownMenuItem(
                                text = { Text(label, color = AdminTextPrimary, fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    selectedHomeModeId = hm.id
                                    homeModeExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        placeholder = { Text("Image URL", fontSize = 13.5.sp, color = AdminTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.weight(1f).testTag("category_add_image_url")
                    )
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier.height(52.dp).testTag("category_add_upload_btn")
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = "Upload image", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Upload", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                if (imageUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Selected category preview",
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF1F5F9))
                            .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val chosenHm = homeModes.find { it.id == selectedHomeModeId }
                        val hmLabel = chosenHm?.let { "${it.titleTop} ${it.titleBottom}".trim() } ?: "General"
                        val artKey = inferArtworkKey(hmLabel, name)
                        vm.addGameMode(
                            title = name,
                            category = hmLabel,
                            artworkKey = artKey,
                            customImageUrl = imageUrl,
                            homeModeId = selectedHomeModeId
                        )
                        name = ""
                        imageUrl = ""
                    },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KgRedPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = AdminCardBorderStrong,
                        disabledContentColor = AdminTextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("category_add_submit_btn")
                ) {
                    Text(
                        text = "Add",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // 2-Column Grid of Game Category Cards matching Screenshot 1
        val rows = sortedModes.chunked(2)
        items(rows.size) { rowIdx ->
            val pair = rows[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEachIndexed { colIdx, mode ->
                    val globalIdx = rowIdx * 2 + colIdx
                    val assignedHomeModeLabel = homeModes.find { it.id == mode.homeModeId }
                        ?.let { "${it.titleTop} ${it.titleBottom}".trim() }
                        ?: mode.category
                    GameCategoryGridCard(
                        index = globalIdx,
                        totalCount = sortedModes.size,
                        mode = mode,
                        homeModeLabel = assignedHomeModeLabel,
                        onMoveUp = { vm.moveGameMode(mode.id, moveUp = true) },
                        onMoveDown = { vm.moveGameMode(mode.id, moveUp = false) },
                        onEdit = { editingMode = mode },
                        onDelete = { deletingMode = mode },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    // Edit Category Dialog
    editingMode?.let { target ->
        var editName by remember(target.id) { mutableStateOf(target.title) }
        var editHomeModeId by remember(target.id) { mutableStateOf(target.homeModeId) }
        var editHomeModeMenu by remember { mutableStateOf(false) }
        var editImg by remember(target.id) { mutableStateOf(target.customImageUrl) }
        var editArtKey by remember(target.id) { mutableStateOf(target.artworkKey) }
        var editEnabled by remember(target.id) { mutableStateOf(target.isEnabled) }

        val editHomeModeLabel = homeModes.find { it.id == editHomeModeId }
            ?.let { "${it.titleTop} ${it.titleBottom}".trim() }
            ?: "— Select Home Mode —"

        val editPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) editImg = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { editingMode = null },
            containerColor = Color.White,
            title = {
                Text(
                    "Edit Category",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        colors = adminDarkFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenuBox(
                        expanded = editHomeModeMenu,
                        onExpandedChange = { editHomeModeMenu = it }
                    ) {
                        OutlinedTextField(
                            value = editHomeModeLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Home Mode") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editHomeModeMenu) },
                            singleLine = true,
                            colors = adminDarkFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = editHomeModeMenu,
                            onDismissRequest = { editHomeModeMenu = false },
                            containerColor = Color.White
                        ) {
                            homeModes.forEach { hm ->
                                val label = "${hm.titleTop} ${hm.titleBottom}".trim()
                                DropdownMenuItem(
                                    text = { Text(label, color = AdminTextPrimary, fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        editHomeModeId = hm.id
                                        editHomeModeMenu = false
                                    }
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = editImg,
                            onValueChange = { editImg = it },
                            label = { Text("Image URL") },
                            singleLine = true,
                            colors = adminDarkFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                editPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = "Upload", modifier = Modifier.size(16.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("br" to "BR", "cs" to "CS", "lw" to "LW").forEach { (key, lbl) ->
                            val selected = editArtKey == key && editImg.isBlank()
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) KgRedPrimary else Color(0xFFF1F5F9))
                                    .border(1.dp, if (selected) KgRedPrimary else AdminCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { editArtKey = key; editImg = "" }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(lbl, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else AdminTextPrimary)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Visible in App", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AdminTextPrimary)
                        Switch(
                            checked = editEnabled,
                            onCheckedChange = { editEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = KgRedPrimary)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val chosenLabel = homeModes.find { it.id == editHomeModeId }
                            ?.let { "${it.titleTop} ${it.titleBottom}".trim() }
                            ?: target.category
                        vm.updateGameMode(
                            modeId = target.id,
                            title = editName,
                            category = chosenLabel,
                            artworkKey = editArtKey,
                            customImageUrl = editImg,
                            isEnabled = editEnabled,
                            homeModeId = editHomeModeId
                        )
                        editingMode = null
                    },
                    enabled = editName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingMode = null }) { Text("Cancel", color = AdminTextMuted) }
            }
        )
    }

    // Delete Confirmation Dialog
    deletingMode?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingMode = null },
            containerColor = Color.White,
            title = { Text("Delete Category?", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = { Text("Remove \"${target.title}\" from game categories?", color = AdminTextMuted, fontSize = 13.5.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteGameMode(target.id)
                        deletingMode = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) { Text("Delete", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deletingMode = null }) { Text("Cancel", color = AdminTextMuted) }
            }
        )
    }
}

@Composable
private fun GameCategoryGridCard(
    index: Int,
    totalCount: Int,
    mode: GameMode,
    homeModeLabel: String,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    AdminWhiteCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.95f)
                .background(Color(0xFFF1F5F9))
        ) {
            if (mode.customImageUrl.isNotBlank()) {
                AsyncImage(
                    model = mode.customImageUrl,
                    contentDescription = mode.title,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(artworkResFor(mode.artworkKey)),
                    contentDescription = mode.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (!mode.isEnabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text("HIDDEN", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "${index + 1}. ${mode.title.uppercase()}",
                fontFamily = OutfitFontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = homeModeLabel,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = KgRedPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = index > 0,
                    modifier = Modifier.size(36.dp).testTag("category_up_${mode.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Move up",
                        tint = if (index > 0) AdminTextPrimary else AdminCardBorderStrong,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = index < totalCount - 1,
                    modifier = Modifier.size(36.dp).testTag("category_down_${mode.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = "Move down",
                        tint = if (index < totalCount - 1) AdminTextPrimary else AdminCardBorderStrong,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp).testTag("category_edit_${mode.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit category",
                        tint = Color(0xFF1D4ED8),
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp).testTag("category_delete_${mode.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete category",
                        tint = KgRedPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
