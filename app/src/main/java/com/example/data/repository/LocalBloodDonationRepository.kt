package com.example.data.repository

import com.example.data.local.BloodRequestDao
import com.example.data.local.DonorDao
import com.example.data.local.SeedData
import com.example.data.local.SessionManager
import com.example.data.local.toEntity
import com.example.domain.model.BloodGroup
import com.example.domain.model.BloodRequest
import com.example.domain.model.DonorProfile
import com.example.domain.model.UrgencyLevel
import com.example.domain.repository.BloodDonationRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

class LocalBloodDonationRepository(
  private val donorDao: DonorDao,
  private val bloodRequestDao: BloodRequestDao,
  private val sessionManager: SessionManager,
) : BloodDonationRepository {

  private val seedMutex = Mutex()

  override fun observeDonors(): Flow<List<DonorProfile>> =
    donorDao.getAllDonors().map { entities -> entities.map { it.toDomain() } }

  override fun observeRequests(): Flow<List<BloodRequest>> =
    bloodRequestDao.getAllRequests().map { entities -> entities.map { it.toDomain() } }

  @OptIn(ExperimentalCoroutinesApi::class)
  override fun observeActiveDonor(): Flow<DonorProfile?> =
    sessionManager.activeDonorId.flatMapLatest { donorId ->
      if (donorId.isNullOrBlank()) {
        flowOf(null)
      } else {
        donorDao.observeDonorById(donorId).map { it?.toDomain() }
      }
    }

  override suspend fun seedInitialDataIfEmpty() {
    seedMutex.withLock {
      val now = System.currentTimeMillis()
      if (donorDao.getDonorCount() == 0) {
        donorDao.insertAll(SeedData.sampleDonors(now))
      }
      if (bloodRequestDao.getRequestCount() == 0) {
        bloodRequestDao.insertAll(SeedData.sampleRequests(now))
      }
    }
  }

  override suspend fun registerDonor(
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
  ): Result<DonorProfile> {
    val cleanName = name.trim()
    val cleanArea = districtArea.trim()
    val cleanPhone = phone.trim()
    val cleanPin = pin.trim()
    val cleanDate = lastDonationDate.trim().ifBlank { "কখনো দান করিনি" }

    if (cleanName.isBlank()) {
      return Result.failure(IllegalArgumentException("অনুগ্রহ করে আপনার নাম লিখুন।"))
    }
    if (cleanArea.isBlank()) {
      return Result.failure(IllegalArgumentException("অনুগ্রহ করে আপনার এলাকা বা উপজেলা লিখুন।"))
    }
    if (cleanPhone.length < 11) {
      return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার মোবাইল নম্বর দিন।"))
    }
    if (!cleanPin.matches(Regex("^\\d{4}$"))) {
      return Result.failure(IllegalArgumentException("৪ সংখ্যার একটি পিন (PIN) সেট করুন।"))
    }

    val generatedId = generateUniqueDonorId()
    val now = System.currentTimeMillis()
    val profile =
      DonorProfile(
        id = generatedId,
        pin = cleanPin,
        name = cleanName,
        bloodGroup = bloodGroup,
        districtArea = cleanArea,
        isAvailable = isAvailable,
        phone = cleanPhone,
        lastDonationDate = cleanDate,
        createdAt = now,
        updatedAt = now,
      )

    donorDao.insertDonor(profile.toEntity())
    sessionManager.setActiveDonorId(generatedId)
    return Result.success(profile)
  }

  override suspend fun loginWithDonorIdAndPin(donorId: String, pin: String): Result<DonorProfile> {
    val normalizedId = normalizeDonorId(donorId)
    val cleanPin = pin.trim()

    if (normalizedId.isBlank()) {
      return Result.failure(IllegalArgumentException("আপনার ডোনার আইডি লিখুন (যেমন: RS-1001)।"))
    }
    if (!cleanPin.matches(Regex("^\\d{4}$"))) {
      return Result.failure(IllegalArgumentException("সঠিক ৪ সংখ্যার পিন লিখুন।"))
    }

    val entity =
      donorDao.getDonorById(normalizedId)
        ?: return Result.failure(
          IllegalArgumentException("এই ডোনার আইডি ($normalizedId) খুঁজে পাওয়া যায়নি।")
        )

    if (entity.pin != cleanPin) {
      return Result.failure(IllegalArgumentException("ভুল পিন! অনুগ্রহ করে সঠিক ৪ সংখ্যার পিন দিন।"))
    }

    sessionManager.setActiveDonorId(entity.id)
    return Result.success(entity.toDomain())
  }

  override suspend fun logout() {
    sessionManager.clearSession()
  }

  override suspend fun updateDonorProfile(donor: DonorProfile): Result<DonorProfile> {
    if (donor.name.trim().isBlank()) {
      return Result.failure(IllegalArgumentException("নাম খালি রাখা যাবে না।"))
    }
    if (donor.districtArea.trim().isBlank()) {
      return Result.failure(IllegalArgumentException("এলাকার নাম খালি রাখা যাবে না।"))
    }
    if (donor.phone.trim().length < 11) {
      return Result.failure(IllegalArgumentException("সঠিক মোবাইল নম্বর দিন।"))
    }
    if (!donor.pin.trim().matches(Regex("^\\d{4}$"))) {
      return Result.failure(IllegalArgumentException("পিন অবশ্যই ৪ সংখ্যার হতে হবে।"))
    }

    val updated = donor.copy(updatedAt = System.currentTimeMillis())
    donorDao.insertDonor(updated.toEntity())
    return Result.success(updated)
  }

  override suspend fun toggleDonorAvailability(donorId: String, isAvailable: Boolean): Result<Unit> {
    donorDao.updateAvailability(donorId, isAvailable, System.currentTimeMillis())
    return Result.success(Unit)
  }

  override suspend fun createBloodRequest(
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
    requesterId: String,
  ): Result<BloodRequest> {
    val cleanHospital = hospitalLocation.trim()
    val cleanArea = districtArea.trim()
    val cleanPhone = contactPhone.trim()
    val cleanPin = pin.trim()

    if (cleanHospital.isBlank()) {
      return Result.failure(IllegalArgumentException("হাসপাতাল বা স্থানের নাম লিখুন।"))
    }
    if (cleanArea.isBlank()) {
      return Result.failure(IllegalArgumentException("এলাকা বা উপজেলা নির্বাচন করুন।"))
    }
    if (cleanPhone.length < 11) {
      return Result.failure(IllegalArgumentException("জরুরি যোগাযোগের সঠিক মোবাইল নম্বর দিন।"))
    }
    if (!cleanPin.matches(Regex("^\\d{4}$"))) {
      return Result.failure(IllegalArgumentException("আবেদন পরিচালনার জন্য ৪ সংখ্যার পিন দিন।"))
    }

    val requestId = generateUniqueRequestId()
    val request =
      BloodRequest(
        id = requestId,
        requesterId = requesterId,
        requesterPin = cleanPin,
        patientName = patientName.trim().ifBlank { "জরুরি রোগী" },
        bloodGroup = bloodGroup,
        bagsNeeded = bagsNeeded.coerceIn(1, 10),
        hospitalLocation = cleanHospital,
        districtArea = cleanArea,
        contactPhone = cleanPhone,
        urgencyLevel = urgencyLevel,
        neededWhen = neededWhen.trim().ifBlank { "যত দ্রুত সম্ভব" },
        notes = notes.trim(),
        isFulfilled = false,
        createdAt = System.currentTimeMillis(),
      )

    bloodRequestDao.insertRequest(request.toEntity())
    return Result.success(request)
  }

  override suspend fun markRequestFulfilled(requestId: String, pin: String): Result<Unit> {
    val entity =
      bloodRequestDao.getRequestById(requestId)
        ?: return Result.failure(IllegalArgumentException("আবেদনটি খুঁজে পাওয়া যায়নি।"))

    if (entity.requesterPin != pin.trim()) {
      return Result.failure(IllegalArgumentException("ভুল পিন! আবেদনকারী ৪-সংখ্যার পিন দিন।"))
    }

    bloodRequestDao.markFulfilled(requestId)
    return Result.success(Unit)
  }

  private suspend fun generateUniqueDonorId(): String {
    repeat(30) {
      val number = Random.nextInt(1042, 9999)
      val candidate = "RS-$number"
      if (donorDao.getDonorById(candidate) == null) {
        return candidate
      }
    }
    return "RS-${System.currentTimeMillis() % 9000 + 1000}"
  }

  private suspend fun generateUniqueRequestId(): String {
    repeat(30) {
      val number = Random.nextInt(2010, 9999)
      val candidate = "REQ-$number"
      if (bloodRequestDao.getRequestById(candidate) == null) {
        return candidate
      }
    }
    return "REQ-${System.currentTimeMillis() % 9000 + 1000}"
  }

  private fun normalizeDonorId(raw: String): String {
    val trimmed = raw.trim().uppercase()
    if (trimmed.isEmpty()) return ""
    return if (trimmed.all { it.isDigit() }) "RS-$trimmed" else trimmed
  }
}
