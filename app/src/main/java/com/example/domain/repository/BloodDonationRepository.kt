package com.example.domain.repository

import com.example.domain.model.BloodGroup
import com.example.domain.model.BloodRequest
import com.example.domain.model.DonorProfile
import com.example.domain.model.UrgencyLevel
import kotlinx.coroutines.flow.Flow

/**
 * Clean repository abstraction for Roktoseba Madhupur.
 *
 * Currently backed by local Room + DataStore persistence.
 * To migrate to Firebase Firestore later, provide a `FirestoreBloodDonationRepository`
 * implementing this exact interface without touching UI or ViewModels.
 */
interface BloodDonationRepository {
  fun observeDonors(): Flow<List<DonorProfile>>

  fun observeRequests(): Flow<List<BloodRequest>>

  fun observeActiveDonor(): Flow<DonorProfile?>

  suspend fun seedInitialDataIfEmpty()

  suspend fun registerDonor(
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
  ): Result<DonorProfile>

  suspend fun loginWithDonorIdAndPin(donorId: String, pin: String): Result<DonorProfile>

  suspend fun logout()

  suspend fun updateDonorProfile(donor: DonorProfile): Result<DonorProfile>

  suspend fun toggleDonorAvailability(donorId: String, isAvailable: Boolean): Result<Unit>

  suspend fun createBloodRequest(
    patientName: String,
    bloodGroup: BloodGroup,
    bagsNeeded: Int,
    hospitalLocation: String,
    districtArea: String,
    contactPhone: String,
    urgencyLevel: UrgencyLevel,
    neededWhen: String,
    notes: String,
    pin: String,
    requesterId: String = "GUEST",
  ): Result<BloodRequest>

  suspend fun markRequestFulfilled(requestId: String, pin: String): Result<Unit>
}
