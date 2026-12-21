package com.example.ui.screens.admin

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.KhelGalliDataState
import com.example.model.GameMode
import com.example.model.Tournament
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class RankPrizeRow(
    val id: Long,
    val fromRank: String = "1",
    val toRank: String = "1",
    val amount: String = ""
)

private fun buildRankRowsFromDistribution(dist: Map<Int, Int>): List<RankPrizeRow> {
    if (dist.isEmpty()) return listOf(RankPrizeRow(id = 1L, fromRank = "1", toRank = "1", amount = ""))
    val sorted = dist.entries.sortedBy { it.key }
    val rows = mutableListOf<RankPrizeRow>()
    var idCounter = 1L
    var startRank = sorted[0].key
    var endRank = sorted[0].key
    var amount = sorted[0].value
    for (i in 1 until sorted.size) {
        val entry = sorted[i]
        if (entry.key == endRank + 1 && entry.value == amount) {
            endRank = entry.key
        } else {
            rows.add(RankPrizeRow(idCounter++, startRank.toString(), endRank.toString(), amount.toString()))
            startRank = entry.key
            endRank = entry.key
            amount = entry.value
        }
    }
    rows.add(RankPrizeRow(idCounter, startRank.toString(), endRank.toString(), amount.toString()))
    return rows
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCreateMatchView(
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    editingMatch: Tournament? = null,
    onDone: () -> Unit
) {
    val isEditing = editingMatch != null
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Section 1: Match Details
    var title by remember(editingMatch?.id) { mutableStateOf(editingMatch?.title ?: "") }
    var selectedMode by remember(editingMatch?.id) {
        mutableStateOf<GameMode?>(
            if (editingMatch != null) {
                state.gameModes.find { it.id == editingMatch.modeId }
                    ?: state.gameModes.find { it.title.equals(editingMatch.mode, ignoreCase = true) }
            } else null
        )
    }
    var categoryExpanded by remember { mutableStateOf(false) }

    val cal = remember { Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) } }
    val dateFmt = remember { SimpleDateFormat("MM/dd/yyyy, h:mm a", Locale.US) }
    var matchTimeLabel by remember(editingMatch?.id) {
        mutableStateOf(editingMatch?.timeLabel?.ifBlank { dateFmt.format(cal.time) } ?: dateFmt.format(cal.time))
    }

    var matchType by remember(editingMatch?.id) {
        mutableStateOf(
            editingMatch?.matchTypeLabel?.ifBlank {
                when {
                    editingMatch.mode.contains("SQUAD", true) -> "Squad"
                    editingMatch.mode.contains("DUO", true) -> "Duo"
                    else -> "Solo"
                }
            } ?: "Solo"
        )
    }
    var typeExpanded by remember { mutableStateOf(false) }

    var mapName by remember(editingMatch?.id) { mutableStateOf(editingMatch?.map ?: "") }
    var totalSlots by remember(editingMatch?.id) { mutableStateOf(editingMatch?.maxPlayers?.toString() ?: "48") }
    var fakeJoinedCount by remember(editingMatch?.id) { mutableStateOf(editingMatch?.fakeJoinedCount?.toString() ?: "0") }
    var bannerUrl by remember(editingMatch?.id) { mutableStateOf(editingMatch?.bannerImageUrl ?: "") }

    // Zero-permission Android Photo Picker for Banner Upload
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            bannerUrl = uri.toString()
        }
    }

    // Section 2: Prize Details
    var entryFee by remember(editingMatch?.id) { mutableStateOf(editingMatch?.entryFee?.toString() ?: "0") }
    var totalPrizePool by remember(editingMatch?.id) { mutableStateOf(editingMatch?.prizePool?.toString() ?: "0") }
    var perKillPrize by remember(editingMatch?.id) { mutableStateOf(editingMatch?.perKillAmount?.toString() ?: "0") }

    // Section 3: Rank-wise Prize Distribution
    val initialRows = remember(editingMatch?.id) {
        if (editingMatch != null) buildRankRowsFromDistribution(editingMatch.prizeDistribution)
        else listOf(RankPrizeRow(id = 1L, fromRank = "1", toRank = "1", amount = ""))
    }
    var rankRows by remember(editingMatch?.id) { mutableStateOf(initialRows) }
    var nextRowId by remember(editingMatch?.id) { mutableLongStateOf((initialRows.maxOfOrNull { it.id } ?: 1L) + 1L) }

    val totalAllocated = remember(rankRows) {
        rankRows.sumOf { row ->
            val from = row.fromRank.toIntOrNull() ?: 0
            val to = row.toRank.toIntOrNull() ?: from
            val amt = row.amount.toIntOrNull() ?: 0
            if (from > 0 && to >= from && amt > 0) (to - from + 1) * amt else 0
        }
    }
    val prizePoolInt = totalPrizePool.toIntOrNull() ?: 0
    val isOverAllocated = prizePoolInt > 0 && totalAllocated > prizePoolInt

    // Section 4: Rules / Description
    var rulesText by remember(editingMatch?.id) {
        mutableStateOf(
            when {
                editingMatch == null -> "- Rule 1\n- Rule 2\n- Rule 3"
                editingMatch.customRules.isNotEmpty() -> editingMatch.customRules.joinToString("\n") { "- $it" }
                editingMatch.description.isNotBlank() -> editingMatch.description
                else -> "- Rule 1\n- Rule 2\n- Rule 3"
            }
        )
    }

    fun openDateTimePicker() {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month)
                cal.set(Calendar.DAY_OF_MONTH, day)
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        cal.set(Calendar.HOUR_OF_DAY, hour)
                        cal.set(Calendar.MINUTE, minute)
                        matchTimeLabel = dateFmt.format(cal.time)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush)
    ) {
        // Header Row: "Create New Match" + "Back to Matches"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdminHeaderBrush)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDone) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = if (isEditing) "Edit Match" else "Create New Match",
                    fontFamily = OutfitFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .clickable(onClick = onDone)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Back to Matches", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // === CARD 1: Match Details ===
            AdminWhiteCard(topAccentColor = AdminCoral) {
                Text(
                    text = "Match Details",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                AdminFieldLabel("Match Title")
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("e.g., Evening Scrims #12", fontSize = 13.sp, color = AdminTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_match_title")
                )

                Spacer(modifier = Modifier.height(12.dp))
                AdminFieldLabel("Game Category")
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedMode?.title ?: "— Select Category —",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        shape = RoundedCornerShape(10.dp),
                        colors = adminFieldColors(),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("create_match_category")
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        containerColor = AdminCardBg
                    ) {
                        state.gameModes.forEach { mode ->
                            DropdownMenuItem(
                                text = {
                                    Text("${mode.title} (${mode.category})", color = AdminTextPrimary, fontSize = 13.sp)
                                },
                                onClick = {
                                    selectedMode = mode
                                    matchType = when {
                                        mode.title.contains("SQUAD", true) -> "Squad"
                                        mode.title.contains("DUO", true) -> "Duo"
                                        else -> "Solo"
                                    }
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                AdminFieldLabel("Match Time")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AdminFieldBg)
                        .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                        .clickable { openDateTimePicker() }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("create_match_time"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(matchTimeLabel, fontSize = 14.sp, color = AdminTextPrimary, fontWeight = FontWeight.Medium)
                    Icon(Icons.Rounded.CalendarToday, contentDescription = "Pick date and time", tint = AdminCoral, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))
                AdminFieldLabel("Match Type")
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = matchType,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        shape = RoundedCornerShape(10.dp),
                        colors = adminFieldColors(),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("create_match_type")
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false },
                        containerColor = AdminCardBg
                    ) {
                        listOf("Solo", "Duo", "Squad").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, color = AdminTextPrimary, fontSize = 13.5.sp) },
                                onClick = {
                                    matchType = option
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                AdminFieldLabel("Map")
                OutlinedTextField(
                    value = mapName,
                    onValueChange = { mapName = it },
                    placeholder = { Text("e.g., Bermuda", fontSize = 13.sp, color = AdminTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_match_map")
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        AdminFieldLabel("Total Slots")
                        OutlinedTextField(
                            value = totalSlots,
                            onValueChange = { totalSlots = it.filter(Char::isDigit) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = adminFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("create_match_slots")
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        AdminFieldLabel("Fake Joined Count")
                        OutlinedTextField(
                            value = fakeJoinedCount,
                            onValueChange = { fakeJoinedCount = it.filter(Char::isDigit) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = adminFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("create_match_fake_count")
                        )
                    }
                }
                Text(
                    text = "Fake Joined Count is display only (adds to visible slot bar).",
                    fontSize = 10.5.sp,
                    color = AdminTextMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))
                AdminFieldLabel("Banner Image (Best Size: 800x450, Formats: jpg, jpeg, png)")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = bannerUrl,
                        onValueChange = { bannerUrl = it },
                        placeholder = { Text("Banner URL", fontSize = 13.sp, color = AdminTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f).testTag("create_match_banner_url")
                    )
                    Button(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminCoral, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier.height(52.dp).testTag("create_match_upload_banner")
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = "Upload banner", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Upload", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
                if (bannerUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = bannerUrl,
                        contentDescription = "Banner preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                    )
                }
            }

            // === CARD 2: Prize Details ===
            AdminWhiteCard(topAccentColor = AdminBlue) {
                Text(
                    text = "Prize Details",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                AdminFieldLabel("Entry Fee")
                OutlinedTextField(
                    value = entryFee,
                    onValueChange = { entryFee = it.filter(Char::isDigit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_match_entry_fee")
                )

                Spacer(modifier = Modifier.height(10.dp))
                AdminFieldLabel("Total Prize Pool")
                OutlinedTextField(
                    value = totalPrizePool,
                    onValueChange = { totalPrizePool = it.filter(Char::isDigit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_match_prize_pool")
                )

                Spacer(modifier = Modifier.height(10.dp))
                AdminFieldLabel("Per Kill Prize")
                OutlinedTextField(
                    value = perKillPrize,
                    onValueChange = { perKillPrize = it.filter(Char::isDigit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_match_per_kill")
                )
            }

            // === CARD 3: Rank-wise Prize Distribution ===
            AdminWhiteCard(topAccentColor = AdminAmber) {
                Text(
                    text = "Rank-wise Prize Distribution",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rankRows.forEachIndexed { idx, row ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AdminCardBgDeep)
                                .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Rank", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AdminTextPrimary)
                                OutlinedTextField(
                                    value = row.fromRank,
                                    onValueChange = { v ->
                                        val clean = v.filter(Char::isDigit)
                                        rankRows = rankRows.toMutableList().also { it[idx] = row.copy(fromRank = clean) }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = adminFieldColors(),
                                    modifier = Modifier.width(64.dp)
                                )
                                Text("to", fontSize = 12.5.sp, color = AdminTextMuted)
                                OutlinedTextField(
                                    value = row.toRank,
                                    onValueChange = { v ->
                                        val clean = v.filter(Char::isDigit)
                                        rankRows = rankRows.toMutableList().also { it[idx] = row.copy(toRank = clean) }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = adminFieldColors(),
                                    modifier = Modifier.width(64.dp)
                                )
                                Text("gets Prize", fontSize = 12.sp, color = AdminTextMuted)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = row.amount,
                                    onValueChange = { v ->
                                        val clean = v.filter(Char::isDigit)
                                        rankRows = rankRows.toMutableList().also { it[idx] = row.copy(amount = clean) }
                                    },
                                    placeholder = { Text("Amount", fontSize = 12.5.sp, color = AdminTextMuted) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = adminFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                if (rankRows.size > 1) {
                                    IconButton(
                                        onClick = { rankRows = rankRows.filterNot { it.id == row.id } },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove rank prize", tint = AdminRedAccent)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        val nextFrom = ((rankRows.lastOrNull()?.toRank?.toIntOrNull() ?: 0) + 1).toString()
                        rankRows = rankRows + RankPrizeRow(id = nextRowId++, fromRank = nextFrom, toRank = nextFrom, amount = "")
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("add_rank_prize_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = AdminCoral, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Rank Prize", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AdminCoral)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Allocated: ",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isOverAllocated) AdminRedAccent else AdminTextMuted
                    )
                    AdminCoinDot(14.dp)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$totalAllocated",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isOverAllocated) AdminRedAccent else AdminTextPrimary
                    )
                    Text(" / ", fontSize = 12.5.sp, color = AdminTextMuted)
                    AdminCoinDot(14.dp)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$prizePoolInt prize pool",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AdminTextMuted
                    )
                }
            }

            // === CARD 4: Rules / Description ===
            AdminWhiteCard(topAccentColor = AdminMint) {
                Text(
                    text = "Rules / Description",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = rulesText,
                    onValueChange = { rulesText = it },
                    placeholder = { Text("- Rule 1\n- Rule 2\n- Rule 3", fontSize = 13.sp, color = AdminTextMuted) },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_match_rules")
                )
            }

            // === Create Match Primary Button ===
            Button(
                onClick = {
                    val chosenMode = selectedMode ?: state.gameModes.first()
                    val dist = mutableMapOf<Int, Int>()
                    rankRows.forEach { r ->
                        val from = r.fromRank.toIntOrNull() ?: 0
                        val to = r.toRank.toIntOrNull() ?: from
                        val amt = r.amount.toIntOrNull() ?: 0
                        if (from > 0 && to >= from && amt > 0) {
                            for (rank in from..to) {
                                dist[rank] = amt
                            }
                        }
                    }
                    if (editingMatch != null) {
                        vm.updateFullMatch(
                            matchId = editingMatch.id,
                            title = title,
                            mode = chosenMode,
                            timeLabel = matchTimeLabel,
                            matchType = matchType,
                            map = mapName,
                            totalSlots = totalSlots.toIntOrNull() ?: editingMatch.maxPlayers,
                            fakeJoinedCount = fakeJoinedCount.toIntOrNull() ?: 0,
                            bannerImageUrl = bannerUrl,
                            entryFee = entryFee.toIntOrNull() ?: 0,
                            totalPrizePool = prizePoolInt,
                            perKillPrize = perKillPrize.toIntOrNull() ?: 0,
                            prizeDistribution = dist,
                            rulesText = rulesText
                        )
                    } else {
                        vm.createFullMatch(
                            title = title,
                            mode = chosenMode,
                            timeLabel = matchTimeLabel,
                            matchType = matchType,
                            map = mapName,
                            totalSlots = totalSlots.toIntOrNull() ?: 48,
                            fakeJoinedCount = fakeJoinedCount.toIntOrNull() ?: 0,
                            bannerImageUrl = bannerUrl,
                            entryFee = entryFee.toIntOrNull() ?: 0,
                            totalPrizePool = prizePoolInt,
                            perKillPrize = perKillPrize.toIntOrNull() ?: 0,
                            prizeDistribution = dist,
                            rulesText = rulesText
                        )
                    }
                    onDone()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdminCoral, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .navigationBarsPadding()
                    .testTag("submit_create_match_button")
            ) {
                Text(
                    text = if (isEditing) "Save Changes" else "Create Match",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AdminFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = AdminTextMuted,
        modifier = Modifier.padding(bottom = 5.dp)
    )
}

@Composable
private fun adminFieldColors() = adminDarkFieldColors()
