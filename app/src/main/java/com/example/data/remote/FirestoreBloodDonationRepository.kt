package com.example.data.remote

import com.example.data.local.SeedData
import com.example.domain.model.BloodGroup
import com.example.domain.model.BloodRequest
import com.example.domain.model.DonorProfile
import com.example.domain.model.UrgencyLevel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class FirestoreBloodDonationRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Firebase-এ প্রবেশ করতে অনুগ্রহ করে Google দিয়ে সাইন-ইন করুন।")
  }

  fun observeDonors(): Flow<List<DonorProfile>> {
    val path = "donors"
    return db
      .collection(path)
      .whereEqualTo("visibility", "community")
      .snapshots()
      .map { snapshot ->
        snapshot
          .toObjects(FirestoreDonor::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toDomain() }
          .sortedWith(
            compareByDescending<DonorProfile> { it.isAvailable }
              .thenByDescending { it.updatedAt }
          )
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeRequests(): Flow<List<BloodRequest>> {
    val path = "blood_requests"
    return db
      .collection(path)
      .whereEqualTo("visibility", "community")
      .snapshots()
      .map { snapshot ->
        snapshot
          .toObjects(
            FirestoreBloodRequest::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .map { it.toDomain() }
          .sortedWith(
            compareBy<BloodRequest> { it.isFulfilled }
              .thenByDescending { it.createdAt }
          )
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeMyDonorProfile(userId: String): Flow<DonorProfile?> {
    val donorFlow =
      db.collection("donors").document(userId).snapshots().map { snap ->
        if (snap.exists()) {
          snap.toObject(FirestoreDonor::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      }
    val accountFlow =
      db.collection("users").document(userId).snapshots().map { snap ->
        if (snap.exists()) {
          snap.toObject(
            FirestoreUserAccount::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        } else {
          null
        }
      }
    return combine(donorFlow, accountFlow) { donor, account ->
        donor?.toDomain(pin = account?.pin ?: "")
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
          handleFirestoreError(exceptionToLog, OperationType.GET, "donors/$userId")
        }
        throw error
      }
  }

  suspend fun seedInitialCommunityDataIfEmpty(): Result<Unit> {
    return try {
      val uid = requireUserId()
      val existingDonors =
        db.collection("donors").whereEqualTo("visibility", "community").limit(1).get().await()
      val existingRequests =
        db.collection("blood_requests").whereEqualTo("visibility", "community").limit(1).get().await()

      if (existingDonors.isEmpty || existingRequests.isEmpty) {
        val batch = db.batch()
        val now = System.currentTimeMillis()
        if (existingDonors.isEmpty) {
          SeedData.sampleDonors(now).forEach { sample ->
            val docId = "sample_${sample.id.lowercase().replace("-", "_")}"
            val docRef = db.collection("donors").document(docId)
            batch.set(
              docRef,
              mapOf(
                "ownerUid" to uid,
                "donorCode" to sample.id,
                "name" to sample.name,
                "bloodGroup" to sample.bloodGroup,
                "districtArea" to sample.districtArea,
                "available" to sample.isAvailable,
                "phone" to sample.phone,
                "lastDonationDate" to sample.lastDonationDate,
                "visibility" to "community",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        if (existingRequests.isEmpty) {
          SeedData.sampleRequests(now).forEach { req ->
            val docId = "sample_${req.id.lowercase().replace("-", "_")}"
            val docRef = db.collection("blood_requests").document(docId)
            batch.set(
              docRef,
              mapOf(
                "ownerUid" to uid,
                "requestCode" to req.id,
                "requesterDonorCode" to "COMMUNITY",
                "patientName" to req.patientName,
                "bloodGroup" to req.bloodGroup,
                "bagsNeeded" to req.bagsNeeded.toLong(),
                "hospitalLocation" to req.hospitalLocation,
                "districtArea" to req.districtArea,
                "contactPhone" to req.contactPhone,
                "urgencyLevel" to req.urgencyLevel,
                "neededWhen" to req.neededWhen,
                "notes" to req.notes,
                "fulfilled" to false,
                "visibility" to "community",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "seed_community")
      Result.failure(e)
    }
  }

  suspend fun registerOrUpdateDonor(
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    existingDonorCode: String? = null,
  ): Result<DonorProfile> {
    val cleanName = name.trim()
    val cleanArea = districtArea.trim()
    val cleanPhone = phone.trim()
    val cleanPin = pin.trim()
    val cleanDate = lastDonationDate.trim().ifBlank { "কখনো দান করিনি" }

    if (cleanName.isBlank() || cleanName.length > 80) {
      return Result.failure(IllegalArgumentException("সঠিক নাম লিখুন (১–৮০ অক্ষর)।"))
    }
    if (cleanArea.isBlank() || cleanArea.length > 100) {
      return Result.failure(IllegalArgumentException("সঠিক এলাকা বা উপজেলা লিখুন।"))
    }
    if (cleanPhone.length < 11 || cleanPhone.length > 25) {
      return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার মোবাইল নম্বর দিন।"))
    }
    if (!cleanPin.matches(Regex("^\\d{4}$"))) {
      return Result.failure(IllegalArgumentException("৪ সংখ্যার একটি পিন (PIN) সেট করুন।"))
    }

    var docPath = "donors"
    return try {
      val uid = requireUserId()
      val donorRef = db.collection("donors").document(uid)
      val userRef = db.collection("users").document(uid)
      docPath = donorRef.path

      val existingDonorSnap = donorRef.get().await()
      val existingUserSnap = userRef.get().await()
      val donorCode =
        existingDonorCode?.takeIf { it.isNotBlank() }
          ?: existingDonorSnap.getString("donorCode")
          ?: "RS-${Random.nextInt(1042, 9999)}"

      val batch = db.batch()
      if (!existingUserSnap.exists()) {
        batch.set(
          userRef,
          mapOf(
            "userId" to uid,
            "donorCode" to donorCode,
            "pin" to cleanPin,
            "name" to cleanName,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      } else {
        batch.update(
          userRef,
          mapOf(
            "donorCode" to donorCode,
            "pin" to cleanPin,
            "name" to cleanName,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }

      if (!existingDonorSnap.exists()) {
        batch.set(
          donorRef,
          mapOf(
            "ownerUid" to uid,
            "donorCode" to donorCode,
            "name" to cleanName,
            "bloodGroup" to bloodGroup.label,
            "districtArea" to cleanArea,
            "available" to isAvailable,
            "phone" to cleanPhone,
            "lastDonationDate" to cleanDate,
            "visibility" to "community",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      } else {
        batch.update(
          donorRef,
          mapOf(
            "donorCode" to donorCode,
            "name" to cleanName,
            "bloodGroup" to bloodGroup.label,
            "districtArea" to cleanArea,
            "available" to isAvailable,
            "phone" to cleanPhone,
            "lastDonationDate" to cleanDate,
            "visibility" to "community",
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }

      batch.commit().await()
      val now = System.currentTimeMillis()
      Result.success(
        DonorProfile(
          id = donorCode,
          ownerUid = uid,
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
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleMyAvailability(isAvailable: Boolean): Result<Unit> {
    var docPath = "donors"
    return try {
      val uid = requireUserId()
      val donorRef = db.collection("donors").document(uid)
      docPath = donorRef.path
      donorRef
        .update(
          mapOf(
            "available" to isAvailable,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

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
    requesterDonorCode: String,
  ): Result<BloodRequest> {
    val cleanHospital = hospitalLocation.trim()
    val cleanArea = districtArea.trim()
    val cleanPhone = contactPhone.trim()
    val cleanPatient = patientName.trim().ifBlank { "জরুরি রোগী" }
    val cleanWhen = neededWhen.trim().ifBlank { "যত দ্রুত সম্ভব" }
    val cleanNotes = notes.trim().take(300)

    if (cleanHospital.isBlank() || cleanHospital.length > 120) {
      return Result.failure(IllegalArgumentException("হাসপাতাল বা স্থানের সঠিক নাম লিখুন।"))
    }
    if (cleanArea.isBlank() || cleanArea.length > 100) {
      return Result.failure(IllegalArgumentException("এলাকা বা উপজেলা নির্বাচন করুন।"))
    }
    if (cleanPhone.length < 11 || cleanPhone.length > 25) {
      return Result.failure(IllegalArgumentException("জরুরি যোগাযোগের সঠিক মোবাইল নম্বর দিন।"))
    }

    var docPath = "blood_requests"
    return try {
      val uid = requireUserId()
      val reqCode = "REQ-${Random.nextInt(2010, 9999)}"
      val docId = "req_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
      val docRef = db.collection("blood_requests").document(docId)
      docPath = docRef.path

      val bags = bagsNeeded.coerceIn(1, 10)
      docRef
        .set(
          mapOf(
            "ownerUid" to uid,
            "requestCode" to reqCode,
            "requesterDonorCode" to requesterDonorCode.ifBlank { "MEMBER" }.take(24),
            "patientName" to cleanPatient.take(80),
            "bloodGroup" to bloodGroup.label,
            "bagsNeeded" to bags.toLong(),
            "hospitalLocation" to cleanHospital,
            "districtArea" to cleanArea,
            "contactPhone" to cleanPhone,
            "urgencyLevel" to urgencyLevel.labelBn,
            "neededWhen" to cleanWhen.take(60),
            "notes" to cleanNotes,
            "fulfilled" to false,
            "visibility" to "community",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      Result.success(
        BloodRequest(
          id = docId,
          ownerUid = uid,
          requesterId = requesterDonorCode,
          patientName = cleanPatient,
          bloodGroup = bloodGroup,
          bagsNeeded = bags,
          hospitalLocation = cleanHospital,
          districtArea = cleanArea,
          contactPhone = cleanPhone,
          urgencyLevel = urgencyLevel,
          neededWhen = cleanWhen,
          notes = cleanNotes,
          isFulfilled = false,
          createdAt = System.currentTimeMillis(),
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun markRequestFulfilled(requestId: String): Result<Unit> {
    var docPath = "blood_requests/$requestId"
    return try {
      requireUserId()
      require(requestId.isNotBlank()) { "আবেদন আইডি সঠিক নয়।" }
      val docRef = db.collection("blood_requests").document(requestId)
      docPath = docRef.path
      docRef
        .update(
          mapOf(
            "fulfilled" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }
}
