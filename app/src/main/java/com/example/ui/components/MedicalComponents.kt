package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BloodGroup
import com.example.domain.model.UrgencyLevel
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenSoft
import com.example.ui.theme.MedicalBorderSoft
import com.example.ui.theme.MedicalCrimson
import com.example.ui.theme.MedicalCrimsonDark
import com.example.ui.theme.MedicalRoseSoft
import com.example.ui.theme.UnavailableSlate
import com.example.ui.theme.UnavailableSlateSoft
import com.example.ui.theme.UrgencyCriticalBg
import com.example.ui.theme.UrgencyUrgentBg
import com.example.ui.theme.UrgencyUrgentSoft

object ContactUtils {
  fun dialPhone(context: Context, phone: String) {
    val cleanNumber = phone.filter { it.isDigit() || it == '+' }
    if (cleanNumber.isBlank()) {
      Toast.makeText(context, "সঠিক ফোন নম্বর পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
      return
    }
    try {
      val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, "ফোন ডায়ালার খোলা যায়নি: $phone", Toast.LENGTH_SHORT).show()
    }
  }

  fun openWhatsApp(context: Context, phone: String, message: String) {
    val digits = phone.filter { it.isDigit() }
    val waNumber =
      when {
        digits.startsWith("880") -> digits
        digits.startsWith("0") -> "88$digits"
        else -> "880$digits"
      }
    try {
      val uri = Uri.parse("https://wa.me/$waNumber?text=${Uri.encode(message)}")
      val intent = Intent(Intent.ACTION_VIEW, uri)
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, "হোয়াটসঅ্যাপ খোলা যায়নি", Toast.LENGTH_SHORT).show()
    }
  }

  private val allowedFacebookHosts =
    setOf(
      "facebook.com",
      "www.facebook.com",
      "m.facebook.com",
      "mbasic.facebook.com",
      "l.facebook.com",
      "fb.com",
      "www.fb.com",
      "m.me",
    )

  fun normalizeFacebookUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    if (trimmed.any { it.isWhitespace() } || trimmed.length > 200) return null

    val lower = trimmed.lowercase()
    val candidate =
      when {
        lower.startsWith("https://") || lower.startsWith("http://") -> trimmed
        lower.startsWith("facebook.com/") ||
          lower.startsWith("www.facebook.com/") ||
          lower.startsWith("m.facebook.com/") ||
          lower.startsWith("mbasic.facebook.com/") ||
          lower.startsWith("fb.com/") ||
          lower.startsWith("www.fb.com/") ||
          lower.startsWith("m.me/") -> "https://$trimmed"
        trimmed.startsWith("@") -> {
          val handle = trimmed.removePrefix("@")
          if (!handle.matches(Regex("^[a-zA-Z0-9._\\-]{2,80}$"))) return null
          "https://www.facebook.com/$handle"
        }
        !trimmed.contains('/') &&
          !trimmed.contains(':') &&
          !trimmed.contains('?') &&
          trimmed.matches(Regex("^[a-zA-Z0-9._\\-]{2,80}$")) &&
          !lower.endsWith(".com") &&
          !lower.endsWith(".net") &&
          !lower.endsWith(".org") -> "https://www.facebook.com/$trimmed"
        else -> return null
      }

    if (candidate.length > 200) return null
    return try {
      val parsed = java.net.URI(candidate)
      val scheme = parsed.scheme?.lowercase()
      val host = parsed.host?.lowercase() ?: return null
      if (scheme != "https" && scheme != "http") return null
      val isFacebookHost =
        host in allowedFacebookHosts || host.endsWith(".facebook.com") || host.endsWith(".fb.com")
      if (!isFacebookHost) return null
      if (scheme == "http") "https://${candidate.removePrefix("http://").removePrefix("HTTP://")}"
      else candidate
    } catch (_: Exception) {
      null
    }
  }

  fun openFacebook(context: Context, facebookInput: String) {
    val url = normalizeFacebookUrl(facebookInput)?.takeIf { it.isNotBlank() }
    if (url == null) {
      Toast.makeText(context, "সঠিক ফেসবুক লিংক পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
      return
    }
    try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, "ফেসবুক প্রোফাইল খোলা যায়নি", Toast.LENGTH_SHORT).show()
    }
  }
}

fun toBengaliDigits(value: Int): String {
  val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
  return value.toString().map { ch -> if (ch in '0'..'9') map[ch - '0'] else ch }.joinToString("")
}

fun formatRelativeTimeBn(timestampMs: Long, nowMs: Long = System.currentTimeMillis()): String {
  val diff = (nowMs - timestampMs).coerceAtLeast(0L)
  val minutes = diff / 60_000L
  val hours = diff / 3_600_000L
  val days = diff / 86_400_000L
  return when {
    minutes < 2 -> "এইমাত্র"
    minutes < 60 -> "${toBengaliDigits(minutes.toInt())} মিনিট আগে"
    hours < 24 -> "${toBengaliDigits(hours.toInt())} ঘণ্টা আগে"
    else -> "${toBengaliDigits(days.toInt())} দিন আগে"
  }
}

@Composable
fun BloodGroupBadge(
  bloodGroup: BloodGroup,
  modifier: Modifier = Modifier,
  size: Dp = 54.dp,
  dimmed: Boolean = false,
) {
  val gradient =
    if (dimmed) {
      Brush.linearGradient(listOf(Color(0xFF94A3B8), Color(0xFF64748B)))
    } else {
      Brush.linearGradient(listOf(MedicalCrimson, MedicalCrimsonDark))
    }

  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(16.dp))
        .background(gradient)
        .border(
          width = 1.5.dp,
          color = if (dimmed) Color(0xFFCBD5E1) else Color(0xFFFFCDD2),
          shape = RoundedCornerShape(16.dp),
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = bloodGroup.label,
      color = Color.White,
      style =
        MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (bloodGroup.label.length >= 3) 16.sp else 18.sp,
        ),
    )
  }
}

@Composable
fun UrgencyBadge(urgencyLevel: UrgencyLevel, isFulfilled: Boolean, modifier: Modifier = Modifier) {
  val (bgColor, textColor, label) =
    if (isFulfilled) {
      Triple(AvailableGreenSoft, AvailableGreen, "রক্ত সংগৃহীত")
    } else {
      when (urgencyLevel) {
        UrgencyLevel.CRITICAL -> Triple(UrgencyCriticalBg, Color.White, urgencyLevel.labelBn)
        UrgencyLevel.URGENT -> Triple(UrgencyUrgentSoft, UrgencyUrgentBg, urgencyLevel.labelBn)
        UrgencyLevel.NORMAL -> Triple(MedicalRoseSoft, MedicalCrimsonDark, urgencyLevel.labelBn)
      }
    }

  Surface(
    modifier = modifier,
    color = bgColor,
    shape = RoundedCornerShape(999.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (isFulfilled) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = null,
          tint = textColor,
          modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
      } else if (urgencyLevel == UrgencyLevel.CRITICAL) {
        Icon(
          imageVector = Icons.Default.Circle,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(8.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
      }
      Text(
        text = label,
        color = textColor,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      )
    }
  }
}

@Composable
fun AvailabilityBadge(isAvailable: Boolean, modifier: Modifier = Modifier) {
  val bg = if (isAvailable) AvailableGreenSoft else UnavailableSlateSoft
  val fg = if (isAvailable) AvailableGreen else UnavailableSlate
  val label = if (isAvailable) "রক্তদানে প্রস্তুত" else "এখন অপ্রস্তুত"

  Surface(modifier = modifier, color = bg, shape = RoundedCornerShape(999.dp)) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(fg))
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        color = fg,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      )
    }
  }
}

@Composable
fun BloodGroupFilterRow(
  selectedGroup: BloodGroup?,
  onSelectGroup: (BloodGroup?) -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  LazyRow(
    modifier = modifier,
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item {
      FilterChip(
        selected = selectedGroup == null,
        onClick = {
          focusManager.clearFocus()
          onSelectGroup(null)
        },
        modifier = Modifier.testTag("${testTagPrefix}_all"),
        label = { Text("সব গ্রুপ") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.Bloodtype,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MedicalCrimson,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
            containerColor = Color.White,
          ),
        border =
          FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selectedGroup == null,
            borderColor = MedicalBorderSoft,
            selectedBorderColor = MedicalCrimson,
          ),
      )
    }
    items(BloodGroup.entries) { group ->
      val selected = selectedGroup == group
      FilterChip(
        selected = selected,
        onClick = {
          focusManager.clearFocus()
          onSelectGroup(if (selected) null else group)
        },
        modifier = Modifier.testTag("${testTagPrefix}_${group.name}"),
        label = {
          Text(
            text = group.label,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MedicalCrimson,
            selectedLabelColor = Color.White,
            containerColor = Color.White,
          ),
        border =
          FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MedicalBorderSoft,
            selectedBorderColor = MedicalCrimson,
          ),
      )
    }
  }
}

@Composable
fun BloodGroupSelectorGrid(
  selectedGroup: BloodGroup,
  onSelectGroup: (BloodGroup) -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val rows = BloodGroup.entries.chunked(4)
  androidx.compose.foundation.layout.Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    rows.forEach { rowGroups ->
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowGroups.forEach { group ->
          val isSelected = selectedGroup == group
          Surface(
            onClick = {
              focusManager.clearFocus()
              onSelectGroup(group)
            },
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .testTag("${testTagPrefix}_${group.name}"),
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) MedicalCrimson else Color.White,
            border =
              BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) MedicalCrimson else MedicalBorderSoft,
              ),
          ) {
            Box(
              modifier = Modifier.padding(vertical = 12.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = group.label,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }
      }
    }
  }
}
