package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.FirestoreBloodDonationRepository
import com.example.domain.model.BloodGroup
import com.example.domain.model.BloodRequest
import com.example.domain.model.DonorProfile
import com.example.domain.model.UrgencyLevel
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
  EMERGENCY_FEED,
  FIND_DONORS,
  REQUEST_BLOOD,
  MY_PROFILE,
}

data class RoktosebaUiState(
  val currentTab: AppTab = AppTab.EMERGENCY_FEED,
  val currentUserId: String = "",
  val allDonors: List<DonorProfile> = emptyList(),
  val filteredDonors: List<DonorProfile> = emptyList(),
  val allRequests: List<BloodRequest> = emptyList(),
  val filteredRequests: List<BloodRequest> = emptyList(),
  val activeDonor: DonorProfile? = null,
  val requestBloodGroupFilter: BloodGroup? = null,
  val donorSearchQuery: String = "",
  val donorBloodGroupFilter: BloodGroup? = null,
  val donorAreaFilter: String? = null,
  val donorAvailableOnly: Boolean = false,
  val newlyRegisteredDonor: DonorProfile? = null,
  val snackbarMessage: String? = null,
  val isLoading: Boolean = true,
  val isSubmitting: Boolean = false,
  val streamError: String? = null,
  val profileError: String? = null,
)

private data class UiControlState(
  val currentTab: AppTab = AppTab.EMERGENCY_FEED,
  val requestBloodGroupFilter: BloodGroup? = null,
  val donorSearchQuery: String = "",
  val donorBloodGroupFilter: BloodGroup? = null,
  val donorAreaFilter: String? = null,
  val donorAvailableOnly: Boolean = false,
  val newlyRegisteredDonor: DonorProfile? = null,
  val registeredDonorFallback: DonorProfile? = null,
  val snackbarMessage: String? = null,
  val isLoading: Boolean = true,
  val isSubmitting: Boolean = false,
  val streamError: String? = null,
  val profileError: String? = null,
)

class RoktosebaViewModel(
  private val repository: FirestoreBloodDonationRepository,
  private val currentUserId: String,
) : ViewModel() {

  private val controlState = MutableStateFlow(UiControlState())

  private val donorsFlow =
    repository
      .observeDonors()
      .retryWhen { cause, attempt ->
        if (cause is CancellationException && unwrapFirestoreException(cause) == null) false
        else if (attempt < 2) {
          delay(1500L)
          true
        } else false
      }
      .catch { error ->
        val firestoreError = unwrapFirestoreException(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing donors", rootError)
        controlState.update {
          it.copy(
            isLoading = false,
            streamError = rootError.localizedMessage ?: "রক্তদাতার তালিকা লোড করা যায়নি।",
          )
        }
        emit(emptyList())
      }

  private val requestsFlow =
    repository
      .observeRequests()
      .retryWhen { cause, attempt ->
        if (cause is CancellationException && unwrapFirestoreException(cause) == null) false
        else if (attempt < 2) {
          delay(1500L)
          true
        } else false
      }
      .catch { error ->
        val firestoreError = unwrapFirestoreException(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing requests", rootError)
        controlState.update {
          it.copy(
            isLoading = false,
            streamError = rootError.localizedMessage ?: "জরুরি আবেদন লোড করা যায়নি।",
          )
        }
        emit(emptyList())
      }

  private val myDonorFlow =
    repository
      .observeMyDonorProfile(currentUserId)
      .retryWhen { cause, attempt ->
        if (cause is CancellationException && unwrapFirestoreException(cause) == null) false
        else if (attempt < 2) {
          delay(1500L)
          true
        } else false
      }
      .catch { error ->
        val firestoreError = unwrapFirestoreException(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing user profile", rootError)
        emit(null)
      }

  val uiState: StateFlow<RoktosebaUiState> =
    combine(donorsFlow, requestsFlow, myDonorFlow, controlState) {
        donors,
        requests,
        activeDonor,
        controls ->
        val filteredRequests =
          requests.filter { req ->
            controls.requestBloodGroupFilter == null ||
              req.bloodGroup == controls.requestBloodGroupFilter
          }

        val query = controls.donorSearchQuery.trim()
        val filteredDonors =
          donors.filter { donor ->
            val matchesGroup =
              controls.donorBloodGroupFilter == null ||
                donor.bloodGroup == controls.donorBloodGroupFilter
            val matchesArea =
              controls.donorAreaFilter == null ||
                donor.districtArea.contains(controls.donorAreaFilter, ignoreCase = true)
            val matchesAvailable = !controls.donorAvailableOnly || donor.isAvailable
            val matchesQuery =
              query.isEmpty() ||
                donor.name.contains(query, ignoreCase = true) ||
                donor.districtArea.contains(query, ignoreCase = true) ||
                donor.id.contains(query, ignoreCase = true) ||
                donor.bloodGroup.label.contains(query, ignoreCase = true)
            matchesGroup && matchesArea && matchesAvailable && matchesQuery
          }

        RoktosebaUiState(
          currentTab = controls.currentTab,
          currentUserId = currentUserId,
          allDonors = donors,
          filteredDonors = filteredDonors,
          allRequests = requests,
          filteredRequests = filteredRequests,
          activeDonor = activeDonor ?: controls.registeredDonorFallback,
          requestBloodGroupFilter = controls.requestBloodGroupFilter,
          donorSearchQuery = controls.donorSearchQuery,
          donorBloodGroupFilter = controls.donorBloodGroupFilter,
          donorAreaFilter = controls.donorAreaFilter,
          donorAvailableOnly = controls.donorAvailableOnly,
          newlyRegisteredDonor = controls.newlyRegisteredDonor,
          snackbarMessage = controls.snackbarMessage,
          isLoading = false,
          isSubmitting = controls.isSubmitting,
          streamError = controls.streamError,
          profileError = controls.profileError,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = RoktosebaUiState(currentUserId = currentUserId),
      )

  init {
    viewModelScope.launch {
      repository.cleanupLegacySampleData()
      controlState.update { it.copy(isLoading = false) }
    }
  }

  fun selectTab(tab: AppTab) {
    controlState.update { it.copy(currentTab = tab) }
  }

  fun setRequestBloodGroupFilter(bloodGroup: BloodGroup?) {
    controlState.update { it.copy(requestBloodGroupFilter = bloodGroup) }
  }

  fun updateDonorSearchQuery(query: String) {
    controlState.update { it.copy(donorSearchQuery = query) }
  }

  fun setDonorBloodGroupFilter(bloodGroup: BloodGroup?) {
    controlState.update { it.copy(donorBloodGroupFilter = bloodGroup) }
  }

  fun setDonorAreaFilter(area: String?) {
    controlState.update { it.copy(donorAreaFilter = area) }
  }

  fun setDonorAvailableOnly(availableOnly: Boolean) {
    controlState.update { it.copy(donorAvailableOnly = availableOnly) }
  }

  fun resetDonorFilters() {
    controlState.update {
      it.copy(
        donorSearchQuery = "",
        donorBloodGroupFilter = null,
        donorAreaFilter = null,
        donorAvailableOnly = false,
      )
    }
  }

  fun clearSnackbar() {
    controlState.update { it.copy(snackbarMessage = null) }
  }

  fun clearProfileError() {
    controlState.update { it.copy(profileError = null) }
  }

  fun dismissNewlyRegisteredBanner() {
    controlState.update { it.copy(newlyRegisteredDonor = null) }
  }

  fun registerDonor(
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    facebookUrl: String = "",
  ) {
    if (controlState.value.isSubmitting) return
    controlState.update { it.copy(isSubmitting = true, profileError = null) }
    viewModelScope.launch {
      val result =
        repository.registerOrUpdateDonor(
          name = name,
          bloodGroup = bloodGroup,
          districtArea = districtArea,
          isAvailable = isAvailable,
          phone = phone,
          lastDonationDate = lastDonationDate,
          pin = pin,
          facebookUrl = facebookUrl,
        )
      result
        .onSuccess { profile ->
          controlState.update {
            it.copy(
              isSubmitting = false,
              profileError = null,
              newlyRegisteredDonor = profile,
              registeredDonorFallback = profile,
              snackbarMessage = "অভিনন্দন! আপনার ডোনার আইডি ${profile.id} ক্লাউডে সেভ হয়েছে।",
            )
          }
        }
        .onFailure { err ->
          val msg = err.message ?: "নিবন্ধন ব্যর্থ হয়েছে।"
          controlState.update {
            it.copy(
              isSubmitting = false,
              profileError = msg,
              snackbarMessage = msg,
            )
          }
        }
    }
  }

  fun toggleActiveDonorAvailability(isAvailable: Boolean) {
    if (uiState.value.activeDonor == null) return
    viewModelScope.launch {
      repository
        .toggleMyAvailability(isAvailable)
        .onSuccess {
          controlState.update {
            it.copy(
              registeredDonorFallback = it.registeredDonorFallback?.copy(isAvailable = isAvailable),
              snackbarMessage =
                if (isAvailable) "আপনার স্ট্যাটাস 'রক্তদানে প্রস্তুত' করা হয়েছে।"
                else "আপনার স্ট্যাটাস 'অপ্রস্তুত' হিসেবে আপডেট হয়েছে।",
            )
          }
        }
        .onFailure { err ->
          controlState.update {
            it.copy(snackbarMessage = err.message ?: "স্ট্যাটাস আপডেট করা যায়নি।")
          }
        }
    }
  }

  fun updateActiveDonorProfile(
    name: String,
    bloodGroup: BloodGroup,
    districtArea: String,
    isAvailable: Boolean,
    phone: String,
    lastDonationDate: String,
    pin: String,
    facebookUrl: String = "",
    onDone: () -> Unit,
  ) {
    val active = uiState.value.activeDonor ?: return
    if (controlState.value.isSubmitting) return
    controlState.update { it.copy(isSubmitting = true, profileError = null) }
    viewModelScope.launch {
      repository
        .registerOrUpdateDonor(
          name = name,
          bloodGroup = bloodGroup,
          districtArea = districtArea,
          isAvailable = isAvailable,
          phone = phone,
          lastDonationDate = lastDonationDate,
          pin = pin,
          facebookUrl = facebookUrl,
          existingDonorCode = active.id,
        )
        .onSuccess { updatedProfile ->
          controlState.update {
            it.copy(
              isSubmitting = false,
              profileError = null,
              registeredDonorFallback = updatedProfile,
              snackbarMessage = "প্রোফাইল সফলভাবে আপডেট হয়েছে।",
            )
          }
          onDone()
        }
        .onFailure { err ->
          val msg = err.message ?: "আপডেট ব্যর্থ হয়েছে।"
          controlState.update {
            it.copy(isSubmitting = false, profileError = msg, snackbarMessage = msg)
          }
        }
    }
  }

  fun createBloodRequest(
    patientName: String,
    bloodGroup: BloodGroup,
    bagsNeeded: Int,
    hospitalLocation: String,
    districtArea: String,
    contactPhone: String,
    urgencyLevel: UrgencyLevel,
    neededWhen: String,
    notes: String,
    facebookUrl: String = "",
    onSuccess: () -> Unit,
  ) {
    if (controlState.value.isSubmitting) return
    controlState.update { it.copy(isSubmitting = true) }
    val requesterCode = uiState.value.activeDonor?.id ?: "MEMBER"
    viewModelScope.launch {
      repository
        .createBloodRequest(
          patientName = patientName,
          bloodGroup = bloodGroup,
          bagsNeeded = bagsNeeded,
          hospitalLocation = hospitalLocation,
          districtArea = districtArea,
          contactPhone = contactPhone,
          urgencyLevel = urgencyLevel,
          neededWhen = neededWhen,
          notes = notes,
          requesterDonorCode = requesterCode,
          facebookUrl = facebookUrl,
        )
        .onSuccess {
          controlState.update {
            it.copy(
              isSubmitting = false,
              snackbarMessage = "জরুরি রক্তের আবেদন সবার জন্য প্রকাশিত হয়েছে!",
              currentTab = AppTab.EMERGENCY_FEED,
            )
          }
          onSuccess()
        }
        .onFailure { err ->
          controlState.update {
            it.copy(isSubmitting = false, snackbarMessage = err.message ?: "আবেদন পোস্ট করা যায়নি।")
          }
        }
    }
  }

  fun markRequestFulfilled(requestId: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository
        .markRequestFulfilled(requestId)
        .onSuccess {
          controlState.update {
            it.copy(snackbarMessage = "আলহামদুলিল্লাহ! আবেদনটি 'সম্পন্ন' হিসেবে চিহ্নিত হয়েছে।")
          }
          onSuccess()
        }
        .onFailure { err ->
          controlState.update {
            it.copy(snackbarMessage = err.message ?: "আপডেট করা যায়নি।")
          }
        }
    }
  }

  private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
    generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()

  private companion object {
    const val TAG = "RoktosebaVM"
  }
}
