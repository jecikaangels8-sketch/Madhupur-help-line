package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.BloodGroup
import com.example.domain.model.DonorProfile
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.BloodGroupFilterRow
import com.example.ui.components.ContactUtils
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBorderSoft
import com.example.ui.theme.MedicalCrimson
import com.example.ui.theme.MedicalCrimsonDark
import com.example.ui.theme.MedicalDivider
import com.example.ui.theme.MedicalRoseSoft
import com.example.ui.theme.WhatsAppGreen

private val areaFilterKeywords =
  listOf("মধুপুর", "ধনবাড়ী", "ঘাটাইল", "গোপালপুর", "টাঙ্গাইল", "মুক্তাগাছা", "ময়মনসিংহ")

@Composable
fun FindDonorsScreen(
  donors: List<DonorProfile>,
  searchQuery: String,
  selectedBloodGroup: BloodGroup?,
  selectedArea: String?,
  availableOnly: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onSelectBloodGroup: (BloodGroup?) -> Unit,
  onSelectArea: (String?) -> Unit,
  onToggleAvailableOnly: (Boolean) -> Unit,
  onResetFilters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier =
              Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("donor_search_input"),
            placeholder = { Text("নাম, এলাকা বা ডোনার আইডি লিখুন (যেমন: মধুপুর)") },
            leadingIcon = {
              Icon(Icons.Default.Search, contentDescription = "খুঁজুন", tint = MedicalCrimson)
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = {
                    focusManager.clearFocus()
                    onSearchQueryChange("")
                  }
                ) {
                  Icon(Icons.Default.Clear, contentDescription = "মুছুন")
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = MedicalCrimson,
                unfocusedBorderColor = MedicalBorderSoft,
              ),
          )

          BloodGroupFilterRow(
            selectedGroup = selectedBloodGroup,
            onSelectGroup = onSelectBloodGroup,
            testTagPrefix = "donor_filter",
          )

          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            item {
              FilterChip(
                selected = selectedArea == null,
                onClick = {
                  focusManager.clearFocus()
                  onSelectArea(null)
                },
                label = { Text("সব এলাকা") },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MedicalRoseSoft,
                    selectedLabelColor = MedicalCrimsonDark,
                    containerColor = Color.White,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedArea == null,
                    borderColor = MedicalBorderSoft,
                    selectedBorderColor = MedicalCrimson,
                  ),
              )
            }
            items(areaFilterKeywords) { area ->
              val isSelected = selectedArea == area
              FilterChip(
                selected = isSelected,
                onClick = {
                  focusManager.clearFocus()
                  onSelectArea(if (isSelected) null else area)
                },
                modifier = Modifier.testTag("area_chip_$area"),
                label = { Text(area) },
                leadingIcon = {
                  Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MedicalRoseSoft,
                    selectedLabelColor = MedicalCrimsonDark,
                    selectedLeadingIconColor = MedicalCrimsonDark,
                    containerColor = Color.White,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MedicalBorderSoft,
                    selectedBorderColor = MedicalCrimson,
                  ),
              )
            }
          }

          Surface(
            onClick = {
              focusManager.clearFocus()
              onToggleAvailableOnly(!availableOnly)
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MedicalBorderSoft),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "এখনই রক্তদানে সক্ষম (Available Now)",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                  text = "মোট ${toBengaliDigits(donors.size)} জন রক্তদাতা পাওয়া গেছে",
                  style = MaterialTheme.typography.bodySmall,
                  color = InkMuted,
                )
              }
              Switch(
                checked = availableOnly,
                onCheckedChange = {
                  focusManager.clearFocus()
                  onToggleAvailableOnly(it)
                },
                modifier = Modifier.testTag("available_only_switch"),
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AvailableGreen,
                  ),
              )
            }
          }
        }
      }

      if (donors.isEmpty()) {
        val hasActiveFilter =
          searchQuery.isNotBlank() ||
            selectedBloodGroup != null ||
            selectedArea != null ||
            availableOnly
        item {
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
                imageVector = Icons.Default.SearchOff,
                contentDescription = null,
                tint = MedicalCrimson.copy(alpha = 0.7f),
                modifier = Modifier.size(44.dp),
              )
              Text(
                text =
                  if (hasActiveFilter) {
                    "এই ফিল্টারে কোনো রক্তদাতা পাওয়া যায়নি"
                  } else {
                    "এখনো কোনো নিবন্ধিত রক্তদাতা নেই"
                  },
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text =
                  if (hasActiveFilter) {
                    "অন্য এলাকা অথবা সব রক্তের গ্রুপ নির্বাচন করে আবার চেষ্টা করুন।"
                  } else {
                    "প্রোফাইল ট্যাব থেকে আপনার আসল ডোনার আইডি তৈরি করে তালিকায় যুক্ত হোন।"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
              if (hasActiveFilter) {
                OutlinedButton(
                  onClick = {
                    focusManager.clearFocus()
                    onResetFilters()
                  },
                  modifier = Modifier.heightIn(min = 48.dp),
                  border = BorderStroke(1.dp, MedicalCrimson),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = MedicalCrimson),
                ) {
                  Text("ফিল্টার রিসেট করুন")
                }
              }
            }
          }
        }
      } else {
        items(items = donors, key = { it.id + it.name }) { donor ->
          DonorCard(
            donor = donor,
            onCallClick = { ContactUtils.dialPhone(context, donor.phone) },
            onWhatsAppClick = {
              val msg =
                "আসসালামু আলাইকুম ${donor.name}, রক্তসেবা মধুপুর অ্যাপে আপনার ${donor.bloodGroup.label} রক্তদাতা প্রোফাইল দেখেছি। জরুরি প্রয়োজনে রক্তদানের বিষয়ে কথা বলতে চাচ্ছিলাম।"
              ContactUtils.openWhatsApp(context, donor.phone, msg)
            },
            onFacebookClick = { ContactUtils.openFacebook(context, donor.facebookUrl) },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun DonorCard(
  donor: DonorProfile,
  onCallClick: () -> Unit,
  onWhatsAppClick: () -> Unit,
  onFacebookClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth().testTag("donor_card_${donor.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, MedicalBorderSoft),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        BloodGroupBadge(
          bloodGroup = donor.bloodGroup,
          size = 54.dp,
          dimmed = !donor.isAvailable,
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AvailabilityBadge(isAvailable = donor.isAvailable)
            Surface(color = MedicalRoseSoft, shape = RoundedCornerShape(999.dp)) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Default.Badge,
                  contentDescription = null,
                  tint = MedicalCrimsonDark,
                  modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = donor.id,
                  color = MedicalCrimsonDark,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                )
              }
            }
          }

          Text(
            text = donor.name,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Default.LocationOn,
            contentDescription = null,
            tint = MedicalCrimson,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = donor.districtArea,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Default.CalendarToday,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "সর্বশেষ রক্তদান: ${donor.lastDonationDate}",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
          )
        }
      }

      HorizontalDivider(color = MedicalDivider)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onCallClick,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("call_donor_${donor.id}"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (donor.isAvailable) MedicalCrimson else Color(0xFF64748B)
            ),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("জরুরি কল")
        }

        OutlinedButton(
          onClick = onWhatsAppClick,
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("whatsapp_donor_${donor.id}"),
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

      if (donor.facebookUrl.isNotBlank()) {
        OutlinedButton(
          onClick = onFacebookClick,
          modifier =
            Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("facebook_donor_${donor.id}"),
          border = BorderStroke(1.dp, FacebookBlue),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = FacebookBlue),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            Icons.Default.Public,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("ফেসবুকে যোগাযোগ করুন")
        }
      }
    }
  }
}
