package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.BloodGroup
import com.example.domain.model.BloodRequest
import com.example.domain.model.DonorProfile
import com.example.domain.model.UrgencyLevel

@Entity(tableName = "donors")
data class DonorEntity(
  @PrimaryKey val id: String,
  val pin: String,
  val name: String,
  val bloodGroup: String,
  val districtArea: String,
  val isAvailable: Boolean,
  val phone: String,
  val lastDonationDate: String,
  val createdAt: Long,
  val updatedAt: Long,
) {
  fun toDomain(): DonorProfile =
    DonorProfile(
      id = id,
      pin = pin,
      name = name,
      bloodGroup = BloodGroup.fromLabel(bloodGroup),
      districtArea = districtArea,
      isAvailable = isAvailable,
      phone = phone,
      lastDonationDate = lastDonationDate,
      createdAt = createdAt,
      updatedAt = updatedAt,
    )
}

fun DonorProfile.toEntity(): DonorEntity =
  DonorEntity(
    id = id,
    pin = pin,
    name = name,
    bloodGroup = bloodGroup.label,
    districtArea = districtArea,
    isAvailable = isAvailable,
    phone = phone,
    lastDonationDate = lastDonationDate,
    createdAt = createdAt,
    updatedAt = updatedAt,
  )

@Entity(tableName = "blood_requests")
data class BloodRequestEntity(
  @PrimaryKey val id: String,
  val requesterId: String,
  val requesterPin: String,
  val patientName: String,
  val bloodGroup: String,
  val bagsNeeded: Int,
  val hospitalLocation: String,
  val districtArea: String,
  val contactPhone: String,
  val urgencyLevel: String,
  val neededWhen: String,
  val notes: String,
  val isFulfilled: Boolean,
  val createdAt: Long,
) {
  fun toDomain(): BloodRequest =
    BloodRequest(
      id = id,
      requesterId = requesterId,
      requesterPin = requesterPin,
      patientName = patientName,
      bloodGroup = BloodGroup.fromLabel(bloodGroup),
      bagsNeeded = bagsNeeded,
      hospitalLocation = hospitalLocation,
      districtArea = districtArea,
      contactPhone = contactPhone,
      urgencyLevel = UrgencyLevel.fromLabel(urgencyLevel),
      neededWhen = neededWhen,
      notes = notes,
      isFulfilled = isFulfilled,
      createdAt = createdAt,
    )
}

fun BloodRequest.toEntity(): BloodRequestEntity =
  BloodRequestEntity(
    id = id,
    requesterId = requesterId,
    requesterPin = requesterPin,
    patientName = patientName,
    bloodGroup = bloodGroup.label,
    bagsNeeded = bagsNeeded,
    hospitalLocation = hospitalLocation,
    districtArea = districtArea,
    contactPhone = contactPhone,
    urgencyLevel = urgencyLevel.labelBn,
    neededWhen = neededWhen,
    notes = notes,
    isFulfilled = isFulfilled,
    createdAt = createdAt,
  )
