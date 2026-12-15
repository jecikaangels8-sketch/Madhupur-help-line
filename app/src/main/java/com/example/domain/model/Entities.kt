package com.example.domain.model

data class DonorProfile(
  val id: String,
  val ownerUid: String = "",
  val pin: String = "",
  val name: String,
  val bloodGroup: BloodGroup,
  val districtArea: String,
  val isAvailable: Boolean,
  val phone: String,
  val lastDonationDate: String,
  val facebookUrl: String = "",
  val createdAt: Long,
  val updatedAt: Long,
)

data class BloodRequest(
  val id: String,
  val ownerUid: String = "",
  val requesterId: String = "MEMBER",
  val requesterPin: String = "",
  val patientName: String,
  val bloodGroup: BloodGroup,
  val bagsNeeded: Int,
  val hospitalLocation: String,
  val districtArea: String,
  val contactPhone: String,
  val urgencyLevel: UrgencyLevel,
  val neededWhen: String,
  val notes: String,
  val facebookUrl: String = "",
  val isFulfilled: Boolean,
  val createdAt: Long,
)
