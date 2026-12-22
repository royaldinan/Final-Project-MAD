package com.euforia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.euforia.app.data.firebase.EuforiaFirebaseManager
import com.euforia.app.data.model.AppNotificationItem
import com.euforia.app.data.model.RetainerSubscription
import com.euforia.app.data.model.RetainerTier
import com.euforia.app.notifications.EuforiaNotificationHelper
import com.euforia.app.ui.theme.EuforiaAccent
import com.euforia.app.ui.theme.EuforiaBg
import com.euforia.app.ui.theme.EuforiaBrand
import com.euforia.app.ui.theme.EuforiaBrandStrong
import com.euforia.app.ui.theme.EuforiaCard
import com.euforia.app.ui.theme.EuforiaDanger
import com.euforia.app.ui.theme.EuforiaEmerald
import com.euforia.app.ui.theme.EuforiaFaint
import com.euforia.app.ui.theme.EuforiaLine
import com.euforia.app.ui.theme.EuforiaLineStrong
import com.euforia.app.ui.theme.EuforiaMuted
import com.euforia.app.ui.theme.EuforiaSurface
import com.euforia.app.ui.theme.EuforiaText
import com.euforia.app.ui.theme.EuforiaTheme
import kotlin.math.roundToInt

class SubscriptionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            EuforiaTheme {
                SubscriptionScreen(
                    onBack = {
                        finish()
                        @Suppress("DEPRECATION")
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubscriptionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val currentUser = remember { EuforiaFirebaseManager.getCurrentUser(context) }

    var selectedTier by remember { mutableStateOf(RetainerTier.GROWTH_INDUSTRIAL) }
    var picName by remember { mutableStateOf(currentUser?.fullName.orEmpty()) }
    var companyName by remember { mutableStateOf(currentUser?.companyName.orEmpty()) }
    var email by remember { mutableStateOf(currentUser?.email.orEmpty()) }
    var phone by remember { mutableStateOf("") }
    var contractPin by remember { mutableStateOf("") }
    var pinVisible by remember { mutableStateOf(false) }

    val industries = remember {
        listOf(
            "Manufaktur & Otomotif",
            "F&B & Farmasi",
            "Logistik & Pergudangan",
            "Energi, Tambang & Kimia",
            "Teknologi & Elektronik"
        )
    }
    var selectedIndustry by remember { mutableStateOf(industries.first()) }
    var industryExpanded by remember { mutableStateOf(false) }

    val kickoffOptions = remember {
        listOf("Minggu Ini (Express)", "Awal Bulan Depan", "Sesuai Jadwal Tender")
    }
    var selectedKickoff by remember { mutableStateOf(kickoffOptions[1]) }
    var kickoffExpanded by remember { mutableStateOf(false) }

    // SeekBars
    var videoQuotaSlider by remember { mutableFloatStateOf(6f) }
    var contractMonthsSlider by remember { mutableFloatStateOf(1f) } // Default 1 bulan!

    // Checkboxes
    var includeTaxInvoice by remember { mutableStateOf(true) }
    var includeLiveTownhall by remember { mutableStateOf(false) }
    var agreeContractTerms by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }

    var subscriptions by remember { mutableStateOf(EuforiaFirebaseManager.getSubscriptions(context)) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EuforiaBrand,
        unfocusedBorderColor = EuforiaLineStrong,
        focusedLabelColor = EuforiaBrand,
        unfocusedLabelColor = EuforiaMuted,
        focusedTextColor = EuforiaText,
        unfocusedTextColor = EuforiaText,
        cursorColor = EuforiaBrand
    )

    val contractMonths = contractMonthsSlider.roundToInt().coerceIn(1, 12)
    val videoQuota = videoQuotaSlider.roundToInt().coerceIn(2, 20)
    val townhallAddon = if (includeLiveTownhall) 1.5 else 0.0
    val estimatedMonthly = selectedTier.monthlyPriceMillions + townhallAddon
    val estimatedTotal = estimatedMonthly * contractMonths

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = EuforiaBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EuforiaSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = EuforiaText
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "Corporate Media Retainer",
                        color = EuforiaText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Paket Kontrak 1 Bulan • B2B & Pabrik",
                        color = EuforiaBrand,
                        fontSize = 12.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header from reference image
                Text(
                    text = "PRODUK BARU",
                    color = EuforiaBrand,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = "Corporate Media Retainer, satu kontrak bulanan untuk semua konten pabrik",
                    color = EuforiaText,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 27.sp
                )

                // 3 Package Cards with RadioButtons
                RetainerTier.entries.forEach { tier ->
                    val isSelected = selectedTier == tier
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) EuforiaBrand else EuforiaLineStrong,
                        animationSpec = tween(220),
                        label = "tierBorder"
                    )
                    val borderWidth by animateDpAsState(
                        targetValue = if (isSelected) 1.5.dp else 1.dp,
                        animationSpec = tween(220),
                        label = "tierWidth"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) EuforiaCard else EuforiaSurface)
                            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
                            .clickable { selectedTier = tier }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                tier.badge?.let { badge ->
                                    Text(
                                        text = badge,
                                        color = EuforiaBg,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .padding(bottom = 6.dp)
                                            .clip(CircleShape)
                                            .background(EuforiaAccent)
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = tier.title,
                                    color = EuforiaMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = tier.priceLabel,
                                        color = EuforiaText,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "/ bulan",
                                        color = EuforiaMuted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedTier = tier },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = EuforiaBrand,
                                    unselectedColor = EuforiaMuted
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tier.description,
                            color = EuforiaMuted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(EuforiaBrand.copy(alpha = 0.28f))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tier.highlight,
                            color = EuforiaText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Contract Configuration Form
                Text(
                    text = "Detail Kontrak & Pengaturan Paket",
                    color = EuforiaText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                OutlinedTextField(
                    value = picName,
                    onValueChange = { picName = it },
                    label = { Text("Nama PIC / Penanggung Jawab") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("Nama Pabrik / Perusahaan") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Bisnis") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Password Input for Contract PIN / Verification
                OutlinedTextField(
                    value = contractPin,
                    onValueChange = { contractPin = it },
                    label = { Text("Password / PIN Otorisasi Kontrak") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = EuforiaBrand)
                    },
                    trailingIcon = {
                        IconButton(onClick = { pinVisible = !pinVisible }) {
                            Icon(
                                imageVector = if (pinVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle password",
                                tint = EuforiaMuted
                            )
                        }
                    },
                    visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Selection (Spinner) - Industry
                ExposedDropdownMenuBox(
                    expanded = industryExpanded,
                    onExpandedChange = { industryExpanded = !industryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedIndustry,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori Industri Pabrik") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = industryExpanded)
                        },
                        colors = fieldColors,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = industryExpanded,
                        onDismissRequest = { industryExpanded = false },
                        containerColor = EuforiaCard
                    ) {
                        industries.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, color = EuforiaText) },
                                onClick = {
                                    selectedIndustry = item
                                    industryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Selection (Spinner) - Kickoff
                ExposedDropdownMenuBox(
                    expanded = kickoffExpanded,
                    onExpandedChange = { kickoffExpanded = !kickoffExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedKickoff,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jadwal Mulai Produksi") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = kickoffExpanded)
                        },
                        colors = fieldColors,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = kickoffExpanded,
                        onDismissRequest = { kickoffExpanded = false },
                        containerColor = EuforiaCard
                    ) {
                        kickoffOptions.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, color = EuforiaText) },
                                onClick = {
                                    selectedKickoff = item
                                    kickoffExpanded = false
                                }
                            )
                        }
                    }
                }

                // SeekBar 1: Durasi Kontrak (default 1 Bulan)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EuforiaCard)
                        .border(1.dp, EuforiaLine, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Durasi Kontrak Retainer", color = EuforiaText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("$contractMonths Bulan", color = EuforiaBrand, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = contractMonthsSlider,
                        onValueChange = { contractMonthsSlider = it },
                        valueRange = 1f..12f,
                        steps = 10,
                        colors = SliderDefaults.colors(
                            thumbColor = EuforiaBrand,
                            activeTrackColor = EuforiaBrandStrong,
                            inactiveTrackColor = EuforiaSurface
                        )
                    )
                    Text(
                        text = "Rekomendasi awal: Paket kontrak 1 bulan (dapat diperpanjang otomatis).",
                        color = EuforiaFaint,
                        fontSize = 11.sp
                    )
                }

                // SeekBar 2: Kuota Konten Video / Bulan
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EuforiaCard)
                        .border(1.dp, EuforiaLine, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Target Kuota Konten / Bulan",
                            color = EuforiaText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$videoQuota Video / bln",
                            color = EuforiaAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = videoQuotaSlider,
                        onValueChange = { videoQuotaSlider = it },
                        valueRange = 2f..20f,
                        steps = 17,
                        colors = SliderDefaults.colors(
                            thumbColor = EuforiaAccent,
                            activeTrackColor = EuforiaBrand,
                            inactiveTrackColor = EuforiaSurface
                        )
                    )
                }

                // Checkboxes
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EuforiaSurface)
                        .border(1.dp, EuforiaLine, RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { includeTaxInvoice = !includeTaxInvoice }
                    ) {
                        Checkbox(
                            checked = includeTaxInvoice,
                            onCheckedChange = { includeTaxInvoice = it },
                            colors = CheckboxDefaults.colors(checkedColor = EuforiaBrandStrong)
                        )
                        Text("Sertakan Invoice Resmi & Faktur Pajak (Vendor Pabrik)", color = EuforiaText, fontSize = 13.sp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { includeLiveTownhall = !includeLiveTownhall }
                    ) {
                        Checkbox(
                            checked = includeLiveTownhall,
                            onCheckedChange = { includeLiveTownhall = it },
                            colors = CheckboxDefaults.colors(checkedColor = EuforiaBrandStrong)
                        )
                        Text("Add-on Live Townhall Multi Kamera (+Rp1,5 jt/bln)", color = EuforiaText, fontSize = 13.sp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { agreeContractTerms = !agreeContractTerms }
                    ) {
                        Checkbox(
                            checked = agreeContractTerms,
                            onCheckedChange = { agreeContractTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = EuforiaBrandStrong)
                        )
                        Text("Saya menyetujui kontrak berlangganan 1 bulan EUFORIA", color = EuforiaMuted, fontSize = 12.sp)
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Khusus Lokasi Pabrik / Kebutuhan") },
                    minLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Summary Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EuforiaCard)
                        .border(1.dp, EuforiaBrand.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Estimasi Total Kontrak ($contractMonths bln)", color = EuforiaMuted, fontSize = 12.sp)
                        Text(
                            text = "Rp${"%.1f".format(estimatedTotal).replace(".", ",")} juta",
                            color = EuforiaText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = selectedTier.title,
                        color = EuforiaBrand,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End
                    )
                }

                AnimatedVisibility(
                    visible = feedback != null,
                    enter = expandVertically(tween(220)) + fadeIn(),
                    exit = shrinkVertically(tween(180)) + fadeOut()
                ) {
                    feedback?.let { msg ->
                        Text(
                            text = msg,
                            color = if (isError) EuforiaDanger else EuforiaEmerald,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(EuforiaCard)
                                .padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (picName.isBlank() || companyName.isBlank() || email.isBlank()) {
                            isError = true
                            feedback = "Lengkapi Nama PIC, Nama Pabrik/Perusahaan, dan Email."
                            return@Button
                        }
                        if (contractPin.length < 4) {
                            isError = true
                            feedback = "Masukkan Password / PIN Otorisasi minimal 4 karakter."
                            return@Button
                        }
                        if (!agreeContractTerms) {
                            isError = true
                            feedback = "Centang persetujuan kontrak berlangganan 1 bulan."
                            return@Button
                        }

                        val subscription = RetainerSubscription(
                            userId = currentUser?.id ?: "guest",
                            picName = picName.trim(),
                            companyName = companyName.trim(),
                            email = email.trim(),
                            phone = phone.trim(),
                            industryCategory = selectedIndustry,
                            tierId = selectedTier.id,
                            tierTitle = selectedTier.title,
                            monthlyPriceMillions = estimatedMonthly,
                            contractMonths = contractMonths,
                            monthlyVideoQuota = videoQuota,
                            includeTaxInvoice = includeTaxInvoice,
                            includeLiveTownhall = includeLiveTownhall,
                            kickoffSchedule = selectedKickoff,
                            notes = notes.trim(),
                            status = "Aktif • Kontrak $contractMonths Bulan"
                        )

                        EuforiaFirebaseManager.saveSubscription(context, subscription) { synced ->
                            subscriptions = EuforiaFirebaseManager.getSubscriptions(context)
                            isError = false
                            feedback = if (synced) {
                                "Paket ${selectedTier.title} ($contractMonths bulan) aktif & tersinkron ke Firebase!"
                            } else {
                                "Paket ${selectedTier.title} ($contractMonths bulan) tersimpan di SQLite & siap sinkron ke Firebase."
                            }

                            val notif = AppNotificationItem(
                                title = "Kontrak Retainer ${selectedTier.title} Aktif",
                                body = "${companyName.trim()} • Rp${"%.1f".format(estimatedMonthly).replace(".", ",")} jt/bln ($contractMonths bulan).",
                                route = "/contact"
                            )
                            EuforiaFirebaseManager.saveNotification(context, notif)
                            EuforiaNotificationHelper.showNotification(
                                context = context,
                                title = notif.title,
                                body = notif.body,
                                route = notif.route
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EuforiaBrandStrong,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Aktifkan Paket Kontrak $contractMonths Bulan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                // Active / Saved Subscriptions History
                if (subscriptions.isNotEmpty()) {
                    Text(
                        text = "Kontrak Retainer Tersimpan (${subscriptions.size})",
                        color = EuforiaText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    subscriptions.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(EuforiaCard)
                                .border(1.dp, EuforiaLineStrong, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EuforiaEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${sub.tierTitle} • ${sub.companyName}",
                                    color = EuforiaText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${sub.contractMonths} Bulan • ${sub.monthlyVideoQuota} video/bln • ${sub.kickoffSchedule}",
                                    color = EuforiaMuted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = if (sub.syncedToFirebase) "SQLite + Firebase Cloud Synced" else "SQLite Saved (Pending Firebase)",
                                    color = if (sub.syncedToFirebase) EuforiaEmerald else EuforiaAccent,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
