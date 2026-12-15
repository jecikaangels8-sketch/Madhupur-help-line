package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.BloodGroup
import com.example.domain.model.DonorProfile
import com.example.domain.model.MadhupurAreas
import com.example.domain.model.UrgencyLevel
import com.example.ui.components.BloodGroupSelectorGrid
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MedicalBorderSoft
import com.example.ui.theme.MedicalCrimson
import com.example.ui.theme.MedicalCrimsonDark
import com.example.ui.theme.MedicalRoseSoft

private val quickHospitals =
  listOf(
    "মধুপুর উপজেলা স্বাস্থ্য কমপ্লেক্স",
    "টাঙ্গাইল মেডিকেল কলেজ হাসপাতাল",
    "ময়মনসিংহ মেডিকেল কলেজ হাসপাতাল",
    "কুমুদিনী হাসপাতাল, মির্জাপুর",
  )

private val quickTimeOptions = listOf("এখনই / জরুরি", "আজকের মধ্যে", "আগামীকাল সকালে")

@Composable
fun RequestBloodScreen(
  activeDonor: DonorProfile?,
  isSubmitting: Boolean,
  onSubmitRequest: (
    patientName: String,
    bloodGroup: BloodGroup,
    bagsNeeded: Int,
    hospitalLocation: String,
    districtArea: String,
    contactPhone: String,
    urgencyLevel: UrgencyLevel,
    neededWhen: String,
    notes: String,
    facebookUrl: String,
    onSuccess: () -> Unit,
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  var patientName by remember { mutableStateOf("") }
  var selectedGroup by remember { mutableStateOf(BloodGroup.O_POS) }
  var bagsNeeded by remember { mutableIntStateOf(1) }
  var hospitalLocation by remember { mutableStateOf("") }
  var districtArea by remember { mutableStateOf("মধুপুর, টাঙ্গাইল") }
  var contactPhone by remember(activeDonor?.id) { mutableStateOf(activeDonor?.phone ?: "") }
  var facebookUrl by
    remember(activeDonor?.id, activeDonor?.facebookUrl) {
      mutableStateOf(activeDonor?.facebookUrl ?: "")
    }
  var urgencyLevel by remember { mutableStateOf(UrgencyLevel.CRITICAL) }
  var neededWhen by remember { mutableStateOf("আজকের মধ্যে") }
  var notes by remember { mutableStateOf("") }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 680.dp)
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = MedicalRoseSoft,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MedicalBorderSoft),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            Icons.Default.CloudDone,
            contentDescription = null,
            tint = MedicalCrimson,
            modifier = Modifier.size(22.dp),
          )
          Column {
            Text(
              text = "সবার ফোনে লাইভ জরুরি আবেদন পোস্ট করুন",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = MedicalCrimsonDark,
            )
            Text(
              text = "আবেদন পোস্ট করার সাথে সাথে মধুপুরের সকল রক্তদাতা এটি রিয়েল-টাইমে দেখতে পাবেন।",
              style = MaterialTheme.typography.bodySmall,
              color = MedicalCrimsonDark.copy(alpha = 0.85f),
            )
          }
        }
      }

      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MedicalBorderSoft),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = "কোন গ্রুপের রক্ত প্রয়োজন?",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          BloodGroupSelectorGrid(
            selectedGroup = selectedGroup,
            onSelectGroup = { selectedGroup = it },
            testTagPrefix = "req_blood",
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "কত ব্যাগ রক্ত প্রয়োজন?",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              )
              Text(
                text = "১ থেকে ১০ ব্যাগ নির্বাচন করুন",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
            }
            Surface(
              color = MedicalRoseSoft,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MedicalBorderSoft),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = {
                    focusManager.clearFocus()
                    if (bagsNeeded > 1) bagsNeeded--
                  },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("bags_minus_button"),
                ) {
                  Icon(Icons.Default.Remove, contentDescription = "কমান", tint = MedicalCrimson)
                }
                Text(
                  text = "${toBengaliDigits(bagsNeeded)} ব্যাগ",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MedicalCrimsonDark,
                  modifier = Modifier.padding(horizontal = 8.dp),
                )
                IconButton(
                  onClick = {
                    focusManager.clearFocus()
                    if (bagsNeeded < 10) bagsNeeded++
                  },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("bags_plus_button"),
                ) {
                  Icon(Icons.Default.Add, contentDescription = "বাড়ান", tint = MedicalCrimson)
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "জরুরিতার মাত্রা",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              UrgencyLevel.entries.forEach { level ->
                val selected = urgencyLevel == level
                FilterChip(
                  selected = selected,
                  onClick = {
                    focusManager.clearFocus()
                    urgencyLevel = level
                  },
                  label = { Text(level.labelBn) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MedicalCrimson,
                      selectedLabelColor = Color.White,
                      containerColor = Color.White,
                    ),
                )
              }
            }
          }

          OutlinedTextField(
            value = hospitalLocation,
            onValueChange = { hospitalLocation = it },
            label = { Text("হাসপাতাল / স্থানের নাম *") },
            placeholder = { Text("যেমন: মধুপুর উপজেলা স্বাস্থ্য কমপ্লেক্স") },
            leadingIcon = {
              Icon(Icons.Default.LocalHospital, contentDescription = null, tint = MedicalCrimson)
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalCrimson,
                unfocusedBorderColor = MedicalBorderSoft,
              ),
            modifier = Modifier.fillMaxWidth().testTag("req_hospital_input"),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickHospitals) { hospital ->
              FilterChip(
                selected = hospitalLocation == hospital,
                onClick = {
                  focusManager.clearFocus()
                  hospitalLocation = hospital
                },
                label = { Text(hospital, maxLines = 1) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MedicalRoseSoft,
                    selectedLabelColor = MedicalCrimsonDark,
                  ),
              )
            }
          }

          OutlinedTextField(
            value = districtArea,
            onValueChange = { districtArea = it },
            label = { Text("এলাকা / উপজেলা *") },
            leadingIcon = {
              Icon(Icons.Default.LocationOn, contentDescription = null, tint = MedicalCrimson)
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalCrimson,
                unfocusedBorderColor = MedicalBorderSoft,
              ),
            modifier = Modifier.fillMaxWidth().testTag("req_area_input"),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MadhupurAreas.suggestedAreas.take(6)) { area ->
              FilterChip(
                selected = districtArea == area,
                onClick = {
                  focusManager.clearFocus()
                  districtArea = area
                },
                label = { Text(area) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MedicalRoseSoft,
                    selectedLabelColor = MedicalCrimsonDark,
                  ),
              )
            }
          }

          OutlinedTextField(
            value = contactPhone,
            onValueChange = { contactPhone = it },
            label = { Text("জরুরি যোগাযোগের নম্বর (ফোন / হোয়াটসঅ্যাপ) *") },
            placeholder = { Text("017XXXXXXXX") },
            leadingIcon = {
              Icon(Icons.Default.Phone, contentDescription = null, tint = MedicalCrimson)
            },
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalCrimson,
                unfocusedBorderColor = MedicalBorderSoft,
              ),
            modifier = Modifier.fillMaxWidth().testTag("req_phone_input"),
          )

          OutlinedTextField(
            value = facebookUrl,
            onValueChange = { facebookUrl = it },
            label = { Text("ফেসবুক প্রোফাইল লিংক / ইউজারনেম (ঐচ্ছিক)") },
            placeholder = { Text("যেমন: facebook.com/yourname বা ইউজারনেম") },
            leadingIcon = {
              Icon(Icons.Default.Public, contentDescription = null, tint = FacebookBlue)
            },
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalCrimson,
                unfocusedBorderColor = MedicalBorderSoft,
              ),
            modifier = Modifier.fillMaxWidth().testTag("req_facebook_input"),
          )

          OutlinedTextField(
            value = patientName,
            onValueChange = { patientName = it },
            label = { Text("রোগীর নাম (ঐচ্ছিক)") },
            placeholder = { Text("যেমন: আব্দুল করিম") },
            leadingIcon = {
              Icon(Icons.Default.Person, contentDescription = null, tint = MedicalCrimson)
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalCrimson,
                unfocusedBorderColor = MedicalBorderSoft,
              ),
            modifier = Modifier.fillMaxWidth().testTag("req_patient_input"),
          )

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "কখন রক্ত প্রয়োজন?",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(quickTimeOptions) { timeLabel ->
                FilterChip(
                  selected = neededWhen == timeLabel,
                  onClick = {
                    focusManager.clearFocus()
                    neededWhen = timeLabel
                  },
                  label = { Text(timeLabel) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MedicalRoseSoft,
                      selectedLabelColor = MedicalCrimsonDark,
                    ),
                )
              }
            }
          }

          OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("অতিরিক্ত তথ্য (রোগীর সমস্যা বা ওয়ার্ড নম্বর)") },
            placeholder = { Text("যেমন: সিজারিয়ান অপারেশন / জরুরি বিভাগ") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalCrimson,
                unfocusedBorderColor = MedicalBorderSoft,
              ),
            modifier = Modifier.fillMaxWidth().testTag("req_notes_input"),
          )

          Button(
            onClick = {
              focusManager.clearFocus()
              onSubmitRequest(
                patientName,
                selectedGroup,
                bagsNeeded,
                hospitalLocation,
                districtArea,
                contactPhone,
                urgencyLevel,
                neededWhen,
                notes,
                facebookUrl,
              ) {
                patientName = ""
                hospitalLocation = ""
                notes = ""
                bagsNeeded = 1
              }
            },
            enabled = !isSubmitting,
            modifier =
              Modifier.fillMaxWidth().height(54.dp).testTag("submit_blood_request_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalCrimson),
            shape = RoundedCornerShape(14.dp),
          ) {
            if (isSubmitting) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("পোস্ট করা হচ্ছে...")
            } else {
              Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "জরুরি আবেদন পোস্ট করুন",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
