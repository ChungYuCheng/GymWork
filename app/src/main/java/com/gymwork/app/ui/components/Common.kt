package com.gymwork.app.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymwork.app.domain.Suggestion
import com.gymwork.app.domain.formatKg
import com.gymwork.app.ui.theme.Good
import com.gymwork.app.ui.theme.Warn

/**
 * 動作示意圖。若 res/drawable 中有 imageKey 對應的圖片就顯示，否則顯示 placeholder。
 */
@SuppressLint("DiscouragedApi")
@Composable
fun ExerciseImage(imageKey: String?, label: String, modifier: Modifier = Modifier, compact: Boolean = false) {
    val ctx = LocalContext.current
    val resId = remember(imageKey) {
        imageKey?.let { ctx.resources.getIdentifier(it, "drawable", ctx.packageName) } ?: 0
    }
    val shape = RoundedCornerShape(if (compact) 10.dp else 16.dp)
    if (resId != 0) {
        Image(
            painter = painterResource(resId),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(shape),
        )
    } else {
        Box(
            modifier
                .clip(shape)
                .background(Brush.linearGradient(listOf(Color(0xFF1C2740), Color(0xFF2A3A5E))))
                .border(1.dp, MaterialTheme.colorScheme.outline, shape),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(
                    Icons.Filled.FitnessCenter, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (compact) 22.dp else 48.dp),
                )
                if (!compact) {
                    Text(label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp))
                    Text("動作示意圖待補", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun SuggestionBadge(s: Suggestion, modifier: Modifier = Modifier) {
    when (s) {
        is Suggestion.Increase -> Pill("可加重 → ${formatKg(s.toKg)} kg", Warn, modifier, icon = true)
        is Suggestion.Keep -> Pill("維持重量，累積次數", Good.copy(alpha = 0.85f), modifier)
        Suggestion.NoHistory -> {}
    }
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier, icon: Boolean = false) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon) Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = color, modifier = Modifier.size(14.dp).padding(end = 2.dp))
        Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

fun dayColor(hex: Long) = Color(hex.toInt())
