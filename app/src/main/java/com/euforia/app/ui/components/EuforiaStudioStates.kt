package com.euforia.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.euforia.app.ui.theme.EuforiaAccent
import com.euforia.app.ui.theme.EuforiaBg
import com.euforia.app.ui.theme.EuforiaBrand
import com.euforia.app.ui.theme.EuforiaBrandStrong
import com.euforia.app.ui.theme.EuforiaCard
import com.euforia.app.ui.theme.EuforiaDanger
import com.euforia.app.ui.theme.EuforiaEmerald
import com.euforia.app.ui.theme.EuforiaLineStrong
import com.euforia.app.ui.theme.EuforiaMuted
import com.euforia.app.ui.theme.EuforiaSurface
import com.euforia.app.ui.theme.EuforiaText

@Composable
fun StudioInitialLoader(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "studioLoader")
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val barPhases = List(5) { idx ->
        infinite.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(460 + idx * 90, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eq_$idx"
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        EuforiaBrandStrong.copy(alpha = 0.20f),
                        EuforiaBg,
                        EuforiaBg
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .scale(pulse)
                        .background(EuforiaBrand.copy(alpha = 0.12f), CircleShape)
                )
                EuforiaMark(size = 82.dp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "EUFORIA",
                color = EuforiaText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "MULTIMEDIA & BROADCASTING",
                color = EuforiaBrand,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp
            )
            Spacer(modifier = Modifier.height(22.dp))
            // Animated Studio Equalizer Bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(24.dp)
            ) {
                barPhases.forEach { state ->
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height((22f * state.value).dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(EuforiaAccent, EuforiaBrandStrong)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun StudioOfflineScreen(
    pageLabel: String = "STUDIO",
    onRetry: () -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenRetainer: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "offlineStudio")

    // Expanding broadcast radar rings
    val ring1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring1"
    )
    val ring2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, delayMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring2"
    )
    val badgeBlink by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink"
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        EuforiaBrandStrong.copy(alpha = 0.14f),
                        EuforiaBg,
                        EuforiaBg
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Animated Broadcast Radar + Studio Mark
        Box(
            modifier = Modifier.size(164.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension / 2f

                listOf(ring1, ring2).forEach { progress ->
                    val radius = (maxR * 0.42f) + (maxR * 0.56f * progress)
                    val alpha = (1f - progress) * 0.45f
                    drawCircle(
                        color = EuforiaBrand.copy(alpha = alpha),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Subtle standby waveform bars under the radar
                val barCount = 9
                val barWidth = 3.dp.toPx()
                val gap = 4.dp.toPx()
                val totalW = barCount * barWidth + (barCount - 1) * gap
                val startX = center.x - totalW / 2f
                val baseY = size.height - 6.dp.toPx()
                for (i in 0 until barCount) {
                    val dist = kotlin.math.abs((wavePhase * barCount) - i)
                    val h = if (dist < 1.8f) 10.dp.toPx() * (1f - dist / 2f) + 3.dp.toPx() else 3.dp.toPx()
                    drawRoundRect(
                        color = EuforiaBrand.copy(alpha = 0.5f),
                        topLeft = Offset(startX + i * (barWidth + gap), baseY - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(EuforiaCard)
                    .border(1.5.dp, EuforiaBrand.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                EuforiaMark(size = 54.dp)
            }

            // Offline Signal Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 14.dp, end = 12.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(EuforiaSurface)
                    .border(1.dp, EuforiaDanger.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SignalWifiOff,
                    contentDescription = "No Signal",
                    tint = EuforiaDanger,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Broadcast Standby Pill
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(EuforiaDanger.copy(alpha = 0.14f))
                .border(1.dp, EuforiaDanger.copy(alpha = 0.4f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(badgeBlink)
                    .background(EuforiaDanger, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "NO SIGNAL • ${pageLabel.uppercase()} STANDBY",
                color = EuforiaDanger,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Koneksi Studio Terputus",
            color = EuforiaText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "EUFORIA Multimedia & Broadcasting memerlukan internet untuk memuat Live Studio, portofolio produksi, dan siaran.",
            color = EuforiaMuted,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Studio Modules Status Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(EuforiaSurface)
                .border(1.dp, EuforiaLineStrong, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Paket Kontrak 1 Bulan", color = EuforiaText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("Tersedia Offline (SQLite)", color = EuforiaEmerald, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EuforiaBrandStrong,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sambungkan Ulang", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenRetainer,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = EuforiaAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Paket 1 Bln", color = EuforiaText, fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = onOpenBrowser,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Buka Browser", color = EuforiaMuted, fontSize = 12.sp)
            }
        }
    }
}
