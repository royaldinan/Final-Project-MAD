package com.euforia.app.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.euforia.app.data.firebase.EuforiaFirebaseManager
import com.euforia.app.data.model.AppNotificationItem
import com.euforia.app.data.model.EventInquiry
import com.euforia.app.data.model.SavedStudioPlan
import com.euforia.app.notifications.EuforiaNotificationHelper
import com.euforia.app.ui.theme.EuforiaAccent
import com.euforia.app.ui.theme.EuforiaBrand
import com.euforia.app.ui.theme.EuforiaBrandStrong
import com.euforia.app.ui.theme.EuforiaCard
import com.euforia.app.ui.theme.EuforiaEmerald
import com.euforia.app.ui.theme.EuforiaFaint
import com.euforia.app.ui.theme.EuforiaLineStrong
import com.euforia.app.ui.theme.EuforiaMuted
import com.euforia.app.ui.theme.EuforiaSurface
import com.euforia.app.ui.theme.EuforiaText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    onDismiss: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onUpdated: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var items by remember { mutableStateOf(EuforiaFirebaseManager.getNotifications(context)) }
    val hasPermission = EuforiaNotificationHelper.hasNotificationPermission(context)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EuforiaSurface,
        contentColor = EuforiaText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notifikasi EUFORIA",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = EuforiaText
                )
                Row {
                    IconButton(onClick = {
                        EuforiaFirebaseManager.markAllNotificationsRead(context)
                        items = EuforiaFirebaseManager.getNotifications(context)
                        onUpdated()
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = "Tandai semua dibaca",
                            tint = EuforiaBrand
                        )
                    }
                }
            }

            if (!hasPermission) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EuforiaCard)
                        .border(1.dp, EuforiaBrand.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Aktifkan izin notifikasi untuk info acara",
                        color = EuforiaMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = EuforiaBrandStrong)
                    ) {
                        Text("Aktifkan", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items, key = { it.id }) { item ->
                    NotificationRow(
                        item = item,
                        onClick = {
                            EuforiaFirebaseManager.markAllNotificationsRead(context)
                            onUpdated()
                            onNavigateRoute(item.route)
                            onDismiss()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = {
                    val sample = AppNotificationItem(
                        title = "EUFORIA Live Studio",
                        body = "Rancang konsep panggung, LED, dan broadcasting acara Anda sekarang.",
                        route = "/studio",
                        isRead = false
                    )
                    EuforiaFirebaseManager.saveNotification(context, sample)
                    EuforiaNotificationHelper.showNotification(
                        context = context,
                        title = sample.title,
                        body = sample.body,
                        route = sample.route
                    )
                    items = EuforiaFirebaseManager.getNotifications(context)
                    onUpdated()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = EuforiaBrand,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kirim Notifikasi Uji Coba", color = EuforiaText)
            }
        }
    }
}

@Composable
private fun NotificationRow(
    item: AppNotificationItem,
    onClick: () -> Unit
) {
    val timeText = remember(item.timestamp) {
        SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(item.timestamp))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(EuforiaCard)
            .border(
                width = 1.dp,
                color = if (item.isRead) EuforiaLineStrong else EuforiaBrand.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!item.isRead) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(EuforiaBrand, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = item.title,
                    color = EuforiaText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
            Text(text = timeText, color = EuforiaFaint, fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.body,
            color = EuforiaMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirebaseWorkspaceSheet(
    currentUrl: String,
    onDismiss: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isFirebaseConnected = remember { EuforiaFirebaseManager.isFirebaseConfigured(context) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var inquiries by remember { mutableStateOf(EuforiaFirebaseManager.getInquiries(context)) }
    var plans by remember { mutableStateOf(EuforiaFirebaseManager.getStudioPlans(context)) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Quick Inquiry form states
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("Corporate Event / Conference") }
    var eventDate by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EuforiaSurface,
        contentColor = EuforiaText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EUFORIA Data & Firebase",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = EuforiaText
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isFirebaseConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudQueue,
                            contentDescription = null,
                            tint = if (isFirebaseConnected) EuforiaEmerald else EuforiaAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFirebaseConnected) {
                                "Firebase Firestore Terhubung"
                            } else {
                                "Mode Antrean Lokal (siap sinkron ke Firebase)"
                            },
                            color = if (isFirebaseConnected) EuforiaEmerald else EuforiaMuted,
                            fontSize = 12.sp
                        )
                    }
                }
                IconButton(onClick = {
                    EuforiaFirebaseManager.syncPendingData(context) { count ->
                        inquiries = EuforiaFirebaseManager.getInquiries(context)
                        plans = EuforiaFirebaseManager.getStudioPlans(context)
                        statusMessage = if (isFirebaseConnected) {
                            "Sinkronisasi Firebase selesai ($count item baru)."
                        } else {
                            "Tambahkan app/google-services.json untuk sinkronisasi otomatis ke Firestore."
                        }
                    }
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = "Sinkronkan ke Firebase",
                        tint = EuforiaBrand
                    )
                }
            }

            statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = msg,
                    color = EuforiaAccent,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EuforiaCard)
                        .padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = EuforiaSurface,
                contentColor = EuforiaText,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = EuforiaBrand
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Kirim Inquiry", fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Riwayat (${inquiries.size})", fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Studio (${plans.size})", fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> {
                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EuforiaBrand,
                        unfocusedBorderColor = EuforiaLineStrong,
                        focusedLabelColor = EuforiaBrand,
                        unfocusedLabelColor = EuforiaMuted,
                        focusedTextColor = EuforiaText,
                        unfocusedTextColor = EuforiaText
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Nama / Perusahaan") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("WhatsApp") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = eventType,
                                onValueChange = { eventType = it },
                                label = { Text("Jenis Acara / Layanan") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = eventDate,
                                    onValueChange = { eventDate = it },
                                    label = { Text("Tanggal Acara") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = budget,
                                    onValueChange = { budget = it },
                                    label = { Text("Estimasi Budget") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Catatan Kebutuhan (Panggung, LED, Live Streaming)") },
                                minLines = 2,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Button(
                                onClick = {
                                    if (name.isBlank() || (email.isBlank() && phone.isBlank())) {
                                        statusMessage = "Isi nama dan minimal email atau nomor WhatsApp."
                                        return@Button
                                    }
                                    val inquiry = EventInquiry(
                                        name = name.trim(),
                                        email = email.trim(),
                                        phone = phone.trim(),
                                        eventType = eventType.trim(),
                                        eventDate = eventDate.trim(),
                                        budget = budget.trim(),
                                        notes = notes.trim(),
                                        sourceUrl = currentUrl
                                    )
                                    EuforiaFirebaseManager.saveInquiry(context, inquiry) { synced ->
                                        inquiries = EuforiaFirebaseManager.getInquiries(context)
                                        statusMessage = if (synced) {
                                            "Inquiry tersimpan & terkirim ke Firebase Firestore."
                                        } else {
                                            "Inquiry tersimpan di antrean lokal (akan tersinkron ke Firebase saat terhubung)."
                                        }
                                        name = ""
                                        email = ""
                                        phone = ""
                                        eventDate = ""
                                        budget = ""
                                        notes = ""
                                        selectedTab = 1
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EuforiaBrandStrong,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Simpan & Kirim Inquiry", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                1 -> {
                    if (inquiries.isEmpty()) {
                        Text(
                            text = "Belum ada data inquiry tersimpan.",
                            color = EuforiaMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(inquiries, key = { it.id }) { item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EuforiaCard)
                                        .border(1.dp, EuforiaLineStrong, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(item.name, fontWeight = FontWeight.SemiBold, color = EuforiaText)
                                        Text(
                                            text = if (item.syncedToFirebase) "Cloud Synced" else "Local Queue",
                                            color = if (item.syncedToFirebase) EuforiaEmerald else EuforiaAccent,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${item.eventType} • ${item.eventDate.ifBlank { "Tanggal fleksibel" }}",
                                        color = EuforiaMuted,
                                        fontSize = 12.sp
                                    )
                                    if (item.notes.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(item.notes, color = EuforiaFaint, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val plan = SavedStudioPlan(
                                    title = "Concept Bookmark (${SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())})",
                                    eventType = "Multimedia & Broadcasting",
                                    guestCount = "Custom",
                                    venueType = "Hybrid / On-site",
                                    summary = "Disimpan dari halaman: $currentUrl",
                                    route = "/studio"
                                )
                                EuforiaFirebaseManager.saveStudioPlan(context, plan) { synced ->
                                    plans = EuforiaFirebaseManager.getStudioPlans(context)
                                    statusMessage = if (synced) {
                                        "Konsep Live Studio tersimpan ke Firebase."
                                    } else {
                                        "Konsep tersimpan lokal & siap disinkronkan ke Firebase."
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = EuforiaBrand)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan Halaman / Konsep Saat Ini", color = EuforiaText)
                        }

                        if (plans.isEmpty()) {
                            Text(
                                text = "Belum ada konsep Live Studio tersimpan.",
                                color = EuforiaMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(plans, key = { it.id }) { plan ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(EuforiaCard)
                                            .border(1.dp, EuforiaLineStrong, RoundedCornerShape(12.dp))
                                            .clickable {
                                                onNavigateRoute(plan.route)
                                                onDismiss()
                                            }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(plan.title, fontWeight = FontWeight.SemiBold, color = EuforiaText, fontSize = 14.sp)
                                            Text(plan.summary, color = EuforiaMuted, fontSize = 12.sp)
                                            Text(
                                                text = if (plan.syncedToFirebase) "Cloud Synced" else "Local Queue",
                                                color = if (plan.syncedToFirebase) EuforiaEmerald else EuforiaAccent,
                                                fontSize = 11.sp
                                            )
                                        }
                                        IconButton(onClick = {
                                            EuforiaFirebaseManager.deleteStudioPlan(context, plan.id)
                                            plans = EuforiaFirebaseManager.getStudioPlans(context)
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Hapus",
                                                tint = EuforiaMuted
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
