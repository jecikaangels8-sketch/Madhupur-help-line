package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.BloodGroup
import com.example.domain.model.BloodRequest
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.BloodGroupFilterRow
import com.example.ui.components.ContactUtils
import com.example.ui.components.UrgencyBadge
import com.example.ui.components.formatRelativeTimeBn
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenSoft
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBorderSoft
import com.example.ui.theme.MedicalCrimson
import com.example.ui.theme.MedicalCrimsonDark
import com.example.ui.theme.MedicalDivider
import com.example.ui.theme.MedicalRoseSoft
import com.example.ui.theme.WhatsAppGreen

@Composable
fun EmergencyFeedScreen(
  requests: List<BloodRequest>,
  currentUserId: String,
  availableDonorsCount: Int,
  totalDonorsCount: Int,
  selectedBloodGroup: BloodGroup?,
  onSelectBloodGroup: (BloodGroup?) -> Unit,
  onNavigateToRequestBlood: () -> Unit,
  onNavigateToFindDonors: (BloodGroup?) -> Unit,
  onMarkRequestFulfilled: (requestId: String, onSuccess: () -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var fulfillTargetRequest by remember { mutableStateOf<BloodRequest?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        EmergencyHeroCard(
          activeRequestsCount = requests.count { !it.isFulfilled },
          availableDonorsCount = availableDonorsCount,
          totalDonorsCount = totalDonorsCount,
          onRequestBloodClick = onNavigateToRequestBlood,
          onFindDonorsClick = { onNavigateToFindDonors(selectedBloodGroup) },
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "জরুরি রক্তের আবেদনসমূহ",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "${toBengaliDigits(requests.size)} টি",
              style = MaterialTheme.typography.labelLarge,
              color = MedicalCrimson,
            )
          }

          BloodGroupFilterRow(
            selectedGroup = selectedBloodGroup,
            onSelectGroup = onSelectBloodGroup,
            testTagPrefix = "feed_filter",
          )
        }
      }

      if (requests.isEmpty()) {
        item {
          EmptyRequestsCard(
            selectedBloodGroup = selectedBloodGroup,
            onResetFilter = { onSelectBloodGroup(null) },
            onRequestBlood = onNavigateToRequestBlood,
          )
        }
      } else {
        items(items = requests, key = { it.id }) { request ->
          BloodRequestCard(
            request = request,
            canMarkFulfilled = !request.isFulfilled && request.ownerUid == currentUserId,
            onCallClick = { ContactUtils.dialPhone(context, request.contactPhone) },
            onWhatsAppClick = {
              val msg =
                "আসসালামু আলাইকুম, রক্তসেবা মধুপুর অ্যাপ থেকে বলছি। ${request.hospitalLocation}-এ ${request.bloodGroup.label} রক্তের (${request.bagsNeeded} ব্যাগ) আবেদনটি দেখেছি।"
              ContactUtils.openWhatsApp(context, request.contactPhone, msg)
            },
            onFacebookClick = { ContactUtils.openFacebook(context, request.facebookUrl) },
            onFulfillClick = { fulfillTargetRequest = request },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }
    }
  }

  fulfillTargetRequest?.let { target ->
    FulfillRequestConfirmDialog(
      request = target,
      onDismiss = { fulfillTargetRequest = null },
      onConfirm = {
        onMarkRequestFulfilled(target.id) { fulfillTargetRequest = null }
      },
    )
  }
}

@Composable
private fun EmergencyHeroCard(
  activeRequestsCount: Int,
  availableDonorsCount: Int,
  totalDonorsCount: Int,
  onRequestBloodClick: () -> Unit,
  onFindDonorsClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, MedicalBorderSoft),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_banner),
          contentDescription = "রক্তসেবা মধুপুর ব্যানার",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, Color(0xCC8E0000))
                )
              )
        )
        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
        ) {
          Text(
            text = "এক ব্যাগ রক্ত, একটি নতুন জীবন",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = "মধুপুর ও আশেপাশের লাইভ স্বেচ্ছাসেবী রক্তদান নেটওয়ার্ক",
            color = Color(0xFFFFEBEE),
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatPill(
          label = "প্রস্তুত রক্তদাতা",
          value = "${toBengaliDigits(availableDonorsCount)}/${toBengaliDigits(totalDonorsCount)} জন",
          containerColor = AvailableGreenSoft,
          contentColor = AvailableGreen,
          modifier = Modifier.weight(1f),
        )
        StatPill(
          label = "সক্রিয় আবেদন",
          value = "${toBengaliDigits(activeRequestsCount)} টি জরুরি",
          containerColor = MedicalRoseSoft,
          contentColor = MedicalCrimsonDark,
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onRequestBloodClick,
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("hero_request_blood_button"),
          colors = ButtonDefaults.buttonColors(containerColor = MedicalCrimson),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Default.AddAlert,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("রক্তের আবেদন", maxLines = 1)
        }

        OutlinedButton(
          onClick = onFindDonorsClick,
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("hero_find_donors_button"),
          border = BorderStroke(1.dp, MedicalCrimson),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MedicalCrimson),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Default.VolunteerActivism,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("রক্তদাতা খুঁজুন", maxLines = 1)
        }
      }
    }
  }
}

@Composable
private fun StatPill(
  label: String,
  value: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(modifier = modifier, color = containerColor, shape = RoundedCornerShape(12.dp)) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.85f),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = contentColor,
      )
    }
  }
}

@Composable
private fun BloodRequestCard(
  request: BloodRequest,
  canMarkFulfilled: Boolean,
  onCallClick: () -> Unit,
  onWhatsAppClick: () -> Unit,
  onFacebookClick: () -> Unit,
  onFulfillClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth().testTag("request_card_${request.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border =
      BorderStroke(
        width = 1.dp,
        color = if (request.isFulfilled) Color(0xFFC8E6C9) else MedicalBorderSoft,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        BloodGroupBadge(
          bloodGroup = request.bloodGroup,
          size = 56.dp,
          dimmed = request.isFulfilled,
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            UrgencyBadge(urgencyLevel = request.urgencyLevel, isFulfilled = request.isFulfilled)
            Surface(
              color = MedicalRoseSoft,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = "${toBengaliDigits(request.bagsNeeded)} ব্যাগ প্রয়োজন",
                color = MedicalCrimsonDark,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
              )
            }
          }

          Text(
            text = request.hospitalLocation,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        InfoIconRow(icon = Icons.Default.LocationOn, text = request.districtArea)
        InfoIconRow(
          icon = Icons.Default.Person,
          text = "রোগী: ${request.patientName}",
        )
        InfoIconRow(
          icon = Icons.Default.Schedule,
          text = "সময়: ${request.neededWhen} (${formatRelativeTimeBn(request.createdAt)})",
        )
      }

      if (request.notes.isNotBlank()) {
        Surface(
          color = Color(0xFFFFFBFB),
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, MedicalDivider),
        ) {
          Text(
            text = request.notes,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            modifier = Modifier.fillMaxWidth().padding(10.dp),
          )
        }
      }

      HorizontalDivider(color = MedicalDivider)

      if (!request.isFulfilled) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onCallClick,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("call_request_${request.id}"),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalCrimson),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("কল করুন")
          }

          OutlinedButton(
            onClick = onWhatsAppClick,
            modifier =
              Modifier.weight(1f).heightIn(min = 48.dp).testTag("whatsapp_request_${request.id}"),
            border = BorderStroke(1.dp, WhatsAppGreen),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Chat,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("হোয়াটসঅ্যাপ")
          }
        }

        if (request.facebookUrl.isNotBlank()) {
          OutlinedButton(
            onClick = onFacebookClick,
            modifier =
              Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("facebook_request_${request.id}"),
            border = BorderStroke(1.dp, FacebookBlue),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = FacebookBlue),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("ফেসবুকে যোগাযোগ করুন")
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "যোগাযোগ: ${request.contactPhone}",
            style = MaterialTheme.typography.labelMedium,
            color = InkMuted,
          )
          if (canMarkFulfilled) {
            TextButton(
              onClick = onFulfillClick,
              modifier = Modifier.heightIn(min = 48.dp).testTag("fulfill_request_${request.id}"),
            ) {
              Icon(
                Icons.Default.CheckCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = AvailableGreen,
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("রক্ত পাওয়া গেছে?", color = AvailableGreen)
            }
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            Icons.Default.CheckCircleOutline,
            contentDescription = null,
            tint = AvailableGreen,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "এই আবেদনের জন্য রক্ত সংগ্রহ সম্পন্ন হয়েছে",
            color = AvailableGreen,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun InfoIconRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MedicalCrimson,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
  }
}

@Composable
private fun EmptyRequestsCard(
  selectedBloodGroup: BloodGroup?,
  onResetFilter: () -> Unit,
  onRequestBlood: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, MedicalBorderSoft),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Default.Bloodtype,
        contentDescription = null,
        tint = MedicalCrimson.copy(alpha = 0.7f),
        modifier = Modifier.size(44.dp),
      )
      Text(
        text =
          if (selectedBloodGroup != null) {
            "${selectedBloodGroup.label} গ্রুপের কোনো সক্রিয় আবেদন নেই"
          } else {
            "এই মুহূর্তে কোনো জরুরি আবেদন নেই"
          },
        style = MaterialTheme.typography.titleMedium,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (selectedBloodGroup != null) {
          OutlinedButton(onClick = onResetFilter, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("সব গ্রুপ দেখুন")
          }
        }
        Button(
          onClick = onRequestBlood,
          modifier = Modifier.heightIn(min = 48.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MedicalCrimson),
        ) {
          Text("আবেদন করুন")
        }
      }
    }
  }
}

@Composable
private fun FulfillRequestConfirmDialog(
  request: BloodRequest,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("আবেদনটি সম্পন্ন হয়েছে?") },
    text = {
      Text(
        text =
          "${request.hospitalLocation}-এ ${request.bloodGroup.label} রক্তের আবেদনটি 'রক্ত সংগৃহীত' হিসেবে চিহ্নিত করতে চান?",
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = AvailableGreen),
        modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_fulfill_button"),
      ) {
        Text("হ্যাঁ, সম্পন্ন হয়েছে")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("বাতিল") }
    },
  )
}
