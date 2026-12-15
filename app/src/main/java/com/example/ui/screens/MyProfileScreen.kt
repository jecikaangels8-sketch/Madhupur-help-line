package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BloodGroup
import com.example.domain.model.DonorProfile
import com.example.domain.model.MadhupurAreas
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.BloodGroupSelectorGrid
import com.example.ui.components.ContactUtils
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

private val lastDonationPresets =
  listOf("কখনো দান করিনি", "৪ মাসের বেশি আগে", "৬ মাসের বেশি আগে", "নভেম্বর, ২০২৬")

@Composable
fun MyProfileScreen(
  activeDonor: DonorProfile?,
  newlyRegisteredDonor: DonorProfile?,
  isSubmitting: Boolean,
  profileError: String? = null,
  onClearProfileError: () -> Unit = {},
  onDismissNewBanner: () -> Unit,
  onRegisterDonor: (
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    facebookUrl: String,
  ) -> Unit,
  onSignOut: () -> Unit,
  onToggleAvailability: (Boolean) -> Unit,
  onUpdateProfile: (
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    facebookUrl: String,
    onDone: () -> Unit,
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    if (activeDonor == null) {
      CreateDonorProfileScreen(
        isSubmitting = isSubmitting,
        profileError = profileError,
        onClearProfileError = onClearProfileError,
        onRegisterDonor = onRegisterDonor,
        onSignOut = onSignOut,
      )
    } else {
      LoggedInDonorDashboard(
        donor = activeDonor,
        isSubmitting = isSubmitting,
        profileError = profileError,
        onClearProfileError = onClearProfileError,
        isJustRegistered = newlyRegisteredDonor?.id == activeDonor.id,
        onDismissNewBanner = onDismissNewBanner,
        onToggleAvailability = onToggleAvailability,
        onUpdateProfile = onUpdateProfile,
        onSignOut = onSignOut,
      )
    }
  }
}

private fun toAsciiDigits(input: String): String =
  buildString(input.length) {
    for (ch in input) {
      append(
        when (ch) {
          '০' -> '0'
          '১' -> '1'
          '২' -> '2'
          '৩' -> '3'
          '৪' -> '4'
          '৫' -> '5'
          '৬' -> '6'
          '৭' -> '7'
          '৮' -> '8'
          '৯' -> '9'
          else -> ch
        }
      )
    }
  }

@Composable
private fun CreateDonorProfileScreen(
  isSubmitting: Boolean,
  profileError: String?,
  onClearProfileError: () -> Unit,
  onRegisterDonor: (
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    facebookUrl: String,
  ) -> Unit,
  onSignOut: () -> Unit,
) {
  val focusManager = LocalFocusManager.current
  var name by remember { mutableStateOf("") }
  var bloodGroup by remember { mutableStateOf(BloodGroup.O_POS) }
  var districtArea by remember { mutableStateOf("মধুপুর, টাঙ্গাইল") }
  var isAvailable by remember { mutableStateOf(true) }
  var phone by remember { mutableStateOf("") }
  var facebookUrl by remember { mutableStateOf("") }
  var lastDonationDate by remember { mutableStateOf("কখনো দান করিনি") }
  var pin by remember { mutableStateOf("") }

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
          Icons.Default.VerifiedUser,
          contentDescription = null,
          tint = MedicalCrimson,
          modifier = Modifier.size(24.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "রক্তদাতা হিসেবে আপনার প্রোফাইল তৈরি করুন",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MedicalCrimsonDark,
          )
          Text(
            text =
              "তথ্য পূরণ করলে সাথে সাথে ডোনার আইডি (RS-XXXX) তৈরি হয়ে Firebase ক্লাউডে সংরক্ষিত হবে।",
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
        OutlinedTextField(
          value = name,
          onValueChange = {
            onClearProfileError()
            name = it
          },
          label = { Text("আপনার পূর্ণ নাম *") },
          placeholder = { Text("যেমন: মোঃ আরিফুল ইসলাম") },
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
          modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
        )

        Text(
          text = "রক্তের গ্রুপ নির্বাচন করুন *",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        )
        BloodGroupSelectorGrid(
          selectedGroup = bloodGroup,
          onSelectGroup = { bloodGroup = it },
          testTagPrefix = "reg_blood",
        )

        OutlinedTextField(
          value = districtArea,
          onValueChange = { districtArea = it },
          label = { Text("জেলা / এলাকা *") },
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
          modifier = Modifier.fillMaxWidth().testTag("reg_area_input"),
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
          value = phone,
          onValueChange = {
            onClearProfileError()
            phone = it
          },
          label = { Text("জরুরি ফোন / হোয়াটসঅ্যাপ নম্বর *") },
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
          modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
        )

        OutlinedTextField(
          value = facebookUrl,
          onValueChange = {
            onClearProfileError()
            facebookUrl = it
          },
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
          modifier = Modifier.fillMaxWidth().testTag("reg_facebook_input"),
        )

        OutlinedTextField(
          value = lastDonationDate,
          onValueChange = { lastDonationDate = it },
          label = { Text("সর্বশেষ রক্তদানের তারিখ") },
          leadingIcon = {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MedicalCrimson)
          },
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MedicalCrimson,
              unfocusedBorderColor = MedicalBorderSoft,
            ),
          modifier = Modifier.fillMaxWidth().testTag("reg_last_donation_input"),
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(lastDonationPresets) { preset ->
            FilterChip(
              selected = lastDonationDate == preset,
              onClick = {
                focusManager.clearFocus()
                lastDonationDate = preset
              },
              label = { Text(preset) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MedicalRoseSoft,
                  selectedLabelColor = MedicalCrimsonDark,
                ),
            )
          }
        }

        Surface(
          onClick = {
            focusManager.clearFocus()
            isAvailable = !isAvailable
          },
          color = if (isAvailable) AvailableGreenSoft else Color(0xFFF8FAFC),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, if (isAvailable) Color(0xFFA7F3D0) else MedicalBorderSoft),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "রক্তদানের স্ট্যাটাস",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              )
              Text(
                text =
                  if (isAvailable) "আমি এখনই রক্তদানে প্রস্তুত" else "এখন রক্তদানের জন্য অপ্রস্তুত",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
            Switch(
              checked = isAvailable,
              onCheckedChange = {
                focusManager.clearFocus()
                isAvailable = it
              },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = AvailableGreen,
                ),
            )
          }
        }

        OutlinedTextField(
          value = pin,
          onValueChange = { raw ->
            onClearProfileError()
            val normalized = toAsciiDigits(raw)
            if (normalized.length <= 4 && normalized.all { c -> c in '0'..'9' }) {
              pin = normalized
            }
          },
          label = { Text("৪-সংখ্যার ব্যক্তিগত পিন সেট করুন *") },
          placeholder = { Text("যেমন: 4589") },
          leadingIcon = {
            Icon(Icons.Default.Lock, contentDescription = null, tint = MedicalCrimson)
          },
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MedicalCrimson,
              unfocusedBorderColor = MedicalBorderSoft,
            ),
          modifier = Modifier.fillMaxWidth().testTag("reg_pin_input"),
        )

        if (!profileError.isNullOrBlank()) {
          Surface(
            color = MedicalRoseSoft,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MedicalCrimson.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("profile_error_banner"),
          ) {
            Text(
              text = profileError,
              color = MedicalCrimsonDark,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        Button(
          onClick = {
            focusManager.clearFocus()
            onRegisterDonor(
              name,
              bloodGroup,
              districtArea,
              isAvailable,
              phone,
              lastDonationDate,
              pin,
              facebookUrl,
            )
          },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("submit_register_button"),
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
            Text("সংরক্ষণ হচ্ছে...")
          } else {
            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "নিবন্ধন করুন ও ডোনার আইডি পান",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }

    OutlinedButton(
      onClick = {
        focusManager.clearFocus()
        onSignOut()
      },
      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sign_out_guest_button"),
      border = BorderStroke(1.dp, MedicalBorderSoft),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = MedicalCrimsonDark),
      shape = RoundedCornerShape(12.dp),
    ) {
      Icon(
        Icons.AutoMirrored.Filled.Logout,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text("Google অ্যাকাউন্ট পরিবর্তন / সাইন-আউট")
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}

@Composable
private fun LoggedInDonorDashboard(
  donor: DonorProfile,
  isSubmitting: Boolean,
  profileError: String?,
  onClearProfileError: () -> Unit,
  isJustRegistered: Boolean,
  onDismissNewBanner: () -> Unit,
  onToggleAvailability: (Boolean) -> Unit,
  onUpdateProfile: (
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    facebookUrl: String,
    onDone: () -> Unit,
  ) -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  var isEditing by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .widthIn(max = 680.dp)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (isJustRegistered) {
      Surface(
        color = AvailableGreenSoft,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AvailableGreen)
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "নিবন্ধন সফল হয়েছে!",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = AvailableGreen,
            )
            Text(
              text = "আপনার ডোনার আইডি ${donor.id} ক্লাউডে সংরক্ষিত হয়েছে।",
              style = MaterialTheme.typography.bodySmall,
              color = AvailableGreen,
            )
          }
          OutlinedButton(
            onClick = onDismissNewBanner,
            modifier = Modifier.heightIn(min = 48.dp),
          ) {
            Text("ঠিক আছে")
          }
        }
      }
    }

    // Digital Donor ID Card
    Card(
      shape = RoundedCornerShape(22.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(MedicalCrimson, MedicalCrimsonDark)))
            .padding(18.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "রক্তসেবা মধুপুর — ডিজিটাল ডোনার কার্ড",
                color = Color(0xFFFFCDD2),
                style = MaterialTheme.typography.labelMedium,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = donor.name,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              )
            }
            BloodGroupBadge(bloodGroup = donor.bloodGroup, size = 56.dp)
          }

          Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = "আপনার ডোনার আইডি (Donor ID)",
                  color = Color(0xFFFFEBEE),
                  style = MaterialTheme.typography.labelSmall,
                )
                Text(
                  text = donor.id,
                  color = Color.White,
                  fontSize = 24.sp,
                  fontWeight = FontWeight.ExtraBold,
                  modifier = Modifier.testTag("profile_donor_id"),
                )
              }
              IconButton(
                onClick = {
                  val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  clipboard.setPrimaryClip(ClipData.newPlainText("Donor ID", donor.id))
                  Toast.makeText(
                      context,
                      "ডোনার আইডি (${donor.id}) কপি হয়েছে",
                      Toast.LENGTH_SHORT,
                    )
                    .show()
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("copy_donor_id_button"),
              ) {
                Icon(
                  Icons.Default.ContentCopy,
                  contentDescription = "আইডি কপি করুন",
                  tint = Color.White,
                )
              }
            }
          }

          Surface(color = Color(0x33000000), shape = RoundedCornerShape(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(10.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                Icons.Default.Key,
                contentDescription = null,
                tint = Color(0xFFFFCDD2),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text =
                  "পিন রিকভারি নোট: আপনার ডোনার আইডি (${donor.id}) এবং ৪-সংখ্যার পিনটি নিরাপদে সংরক্ষিত আছে। একই Google অ্যাকাউন্ট দিয়ে যেকোনো ফোন থেকে এটি স্বয়ংক্রিয়ভাবে সিঙ্ক হবে।",
                color = Color(0xFFFFEBEE),
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      }
    }

    // Full-row clickable Availability Toggle Card
    Card(
      onClick = {
        focusManager.clearFocus()
        onToggleAvailability(!donor.isAvailable)
      },
      shape = RoundedCornerShape(18.dp),
      colors =
        CardDefaults.cardColors(
          containerColor = if (donor.isAvailable) AvailableGreenSoft else Color.White
        ),
      border =
        BorderStroke(
          1.dp,
          if (donor.isAvailable) Color(0xFFA7F3D0) else MedicalBorderSoft,
        ),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          AvailabilityBadge(isAvailable = donor.isAvailable)
          Text(
            text =
              if (donor.isAvailable) "আপনি জরুরি রক্তদানের জন্য দৃশ্যমান আছেন"
              else "আপনার প্রোফাইল বর্তমানে অপ্রস্তুত হিসেবে চিহ্নিত",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
        Switch(
          checked = donor.isAvailable,
          onCheckedChange = {
            focusManager.clearFocus()
            onToggleAvailability(it)
          },
          modifier = Modifier.testTag("profile_availability_switch"),
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = AvailableGreen,
            ),
        )
      }
    }

    if (!isEditing) {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MedicalBorderSoft),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "ব্যক্তিগত তথ্য",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          HorizontalDivider(color = MedicalDivider)
          ProfileDetailRow("রক্তের গ্রুপ", donor.bloodGroup.bengaliTitle)
          ProfileDetailRow("এলাকা / উপজেলা", donor.districtArea)
          ProfileDetailRow("ফোন / হোয়াটসঅ্যাপ", donor.phone)
          ProfileDetailRow(
            "ফেসবুক অ্যাকাউন্ট",
            if (donor.facebookUrl.isNotBlank()) "যুক্ত আছে" else "যোগ করা হয়নি",
          )
          ProfileDetailRow("সর্বশেষ রক্তদান", donor.lastDonationDate)

          if (donor.facebookUrl.isNotBlank()) {
            OutlinedButton(
              onClick = { ContactUtils.openFacebook(context, donor.facebookUrl) },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_my_facebook_button"),
              border = BorderStroke(1.dp, FacebookBlue),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = FacebookBlue),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("আমার ফেসবুক প্রোফাইল দেখুন")
            }
          }

          Spacer(modifier = Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = { isEditing = true },
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("edit_profile_button"),
              colors = ButtonDefaults.buttonColors(containerColor = MedicalCrimson),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("তথ্য আপডেট")
            }
            OutlinedButton(
              onClick = onSignOut,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("logout_button"),
              border = BorderStroke(1.dp, MedicalBorderSoft),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = MedicalCrimsonDark),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(
                Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("সাইন-আউট")
            }
          }
        }
      }
    } else {
      EditDonorForm(
        donor = donor,
        isSubmitting = isSubmitting,
        profileError = profileError,
        onClearProfileError = onClearProfileError,
        onSave = { name, group, area, available, phone, date, pin, fbUrl ->
          onUpdateProfile(name, group, area, available, phone, date, pin, fbUrl) { isEditing = false }
        },
        onCancel = {
          focusManager.clearFocus()
          onClearProfileError()
          isEditing = false
        },
      )
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun EditDonorForm(
  donor: DonorProfile,
  isSubmitting: Boolean,
  profileError: String?,
  onClearProfileError: () -> Unit,
  onSave: (
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    facebookUrl: String,
  ) -> Unit,
  onCancel: () -> Unit,
) {
  val focusManager = LocalFocusManager.current
  var name by remember(donor.id) { mutableStateOf(donor.name) }
  var bloodGroup by remember(donor.id) { mutableStateOf(donor.bloodGroup) }
  var districtArea by remember(donor.id) { mutableStateOf(donor.districtArea) }
  var phone by remember(donor.id) { mutableStateOf(donor.phone) }
  var facebookUrl by remember(donor.id) { mutableStateOf(donor.facebookUrl) }
  var lastDonationDate by remember(donor.id) { mutableStateOf(donor.lastDonationDate) }
  var pin by remember(donor.id) { mutableStateOf(donor.pin.ifBlank { "1234" }) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, MedicalCrimson.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "প্রোফাইল তথ্য সংশোধন করুন",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      )

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("পূর্ণ নাম") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      BloodGroupSelectorGrid(
        selectedGroup = bloodGroup,
        onSelectGroup = { bloodGroup = it },
        testTagPrefix = "edit_blood",
      )

      OutlinedTextField(
        value = districtArea,
        onValueChange = { districtArea = it },
        label = { Text("এলাকা / উপজেলা") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("ফোন / হোয়াটসঅ্যাপ") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = facebookUrl,
        onValueChange = {
          onClearProfileError()
          facebookUrl = it
        },
        label = { Text("ফেসবুক প্রোফাইল লিংক / ইউজারনেম (ঐচ্ছিক)") },
        placeholder = { Text("যেমন: facebook.com/yourname বা ইউজারনেম") },
        leadingIcon = {
          Icon(Icons.Default.Public, contentDescription = null, tint = FacebookBlue)
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("edit_facebook_input"),
      )

      OutlinedTextField(
        value = lastDonationDate,
        onValueChange = { lastDonationDate = it },
        label = { Text("সর্বশেষ রক্তদানের তারিখ") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = pin,
        onValueChange = { raw ->
          onClearProfileError()
          val normalized = toAsciiDigits(raw)
          if (normalized.length <= 4 && normalized.all { c -> c in '0'..'9' }) {
            pin = normalized
          }
        },
        label = { Text("৪-সংখ্যার পিন (PIN)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      if (!profileError.isNullOrBlank()) {
        Surface(
          color = MedicalRoseSoft,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, MedicalCrimson.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = profileError,
            color = MedicalCrimsonDark,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onCancel,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("বাতিল")
        }
        Button(
          onClick = {
            focusManager.clearFocus()
            onSave(
              name,
              bloodGroup,
              districtArea,
              donor.isAvailable,
              phone,
              lastDonationDate,
              pin,
              facebookUrl,
            )
          },
          enabled = !isSubmitting,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_profile_button"),
          colors = ButtonDefaults.buttonColors(containerColor = MedicalCrimson),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(if (isSubmitting) "সেভ হচ্ছে..." else "সংরক্ষণ করুন")
        }
      }
    }
  }
}
