package com.example.data.remote

import androidx.annotation.Keep
import com.example.domain.model.BloodGroup
import com.example.domain.model.BloodRequest
import com.example.domain.model.DonorProfile
import com.example.domain.model.UrgencyLevel
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserAccount(
  @DocumentId val id: String = "",
  val userId: String = "",
  val donorCode: String = "",
  val pin: String = "",
  val name: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreDonor(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val donorCode: String = "",
  val name: String = "",
  val bloodGroup: String = "O+",
  val districtArea: String = "",
  val available: Boolean = true,
  val phone: String = "",
  val lastDonationDate: String = "কখনো দান করিনি",
  val facebookUrl: String = "",
  val visibility: String = "community",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(pin: String = ""): DonorProfile {
    val createdMs = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = updatedAt?.toDate()?.time ?: createdMs
    return DonorProfile(
      id = donorCode.ifBlank { id },
      ownerUid = ownerUid,
      pin = pin,
      name = name,
      bloodGroup = BloodGroup.fromLabel(bloodGroup),
      districtArea = districtArea,
      isAvailable = available,
      phone = phone,
      lastDonationDate = lastDonationDate,
      facebookUrl = facebookUrl,
      createdAt = createdMs,
      updatedAt = updatedMs,
    )
  }
}

@Keep
@IgnoreExtraProperties
data class FirestoreBloodRequest(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val requestCode: String = "",
  val requesterDonorCode: String = "MEMBER",
  val patientName: String = "",
  val bloodGroup: String = "O+",
  val bagsNeeded: Long = 1L,
  val hospitalLocation: String = "",
  val districtArea: String = "",
  val contactPhone: String = "",
  val urgencyLevel: String = "জরুরি",
  val neededWhen: String = "আজকের মধ্যে",
  val notes: String = "",
  val facebookUrl: String = "",
  val fulfilled: Boolean = false,
  val visibility: String = "community",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(): BloodRequest {
    val createdMs = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    return BloodRequest(
      id = id,
      ownerUid = ownerUid,
      requesterId = requesterDonorCode,
      requesterPin = "",
      patientName = patientName,
      bloodGroup = BloodGroup.fromLabel(bloodGroup),
      bagsNeeded = bagsNeeded.toInt().coerceIn(1, 10),
      hospitalLocation = hospitalLocation,
      districtArea = districtArea,
      contactPhone = contactPhone,
      urgencyLevel = UrgencyLevel.fromLabel(urgencyLevel),
      neededWhen = neededWhen,
      notes = notes,
      facebookUrl = facebookUrl,
      isFulfilled = fulfilled,
      createdAt = createdMs,
    )
  }
}
