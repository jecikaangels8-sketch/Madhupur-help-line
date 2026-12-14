package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddAlert
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.remote.FirestoreBloodDonationRepository
import com.example.domain.model.DonorProfile
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.EmergencyFeedScreen
import com.example.ui.screens.FindDonorsScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.RequestBloodScreen
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MedicalBorderSoft
import com.example.ui.theme.MedicalCrimson
import com.example.ui.theme.MedicalCrimsonDark
import com.example.ui.theme.MedicalDivider
import com.example.ui.theme.MedicalRoseSoft
import com.example.ui.theme.RoktosebaTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.RoktosebaViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private const val APP_CHECK_TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

private fun configureAppCheck(context: Context, intent: Intent?) {
  try {
    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    }

    if (BuildConfig.DEBUG) {
      val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
      if (!debugToken.isNullOrEmpty()) {
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs =
          context.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE,
          )
        prefs.edit().putString(DEBUG_SECRET_KEY, debugToken).commit()
        Log.d(APP_CHECK_TAG, "App Check debug secret configured successfully.")
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
          DebugAppCheckProviderFactory.getInstance()
        )
        Log.d(APP_CHECK_TAG, "DebugAppCheckProviderFactory installed.")
      } else {
        Log.w(
          APP_CHECK_TAG,
          "No debug token found in Intent extra; skipping DebugAppCheckProviderFactory on real device.",
        )
      }
    } else {
      val resId =
        context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
      if (resId != 0) {
        val siteKey = context.getString(resId)
        if (siteKey.isNotBlank()) {
          FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            RecaptchaAppCheckProviderFactory.getInstance(siteKey)
          )
          Log.d(APP_CHECK_TAG, "RecaptchaAppCheckProviderFactory installed.")
        } else {
          Log.e(APP_CHECK_TAG, "recaptcha_site_key resource string is blank.")
        }
      } else {
        Log.e(APP_CHECK_TAG, "recaptcha_site_key string resource not found in package.")
      }
    }
  } catch (e: Exception) {
    Log.e(APP_CHECK_TAG, "Failed to initialize Firebase App Check", e)
  }
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      RoktosebaTheme {
        AppNavigation()
      }
    }
  }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser) }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
  val currentUser by
    auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val user = currentUser

  if (user == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    key(user.uid) {
      val viewModel: RoktosebaViewModel =
        viewModel(
          key = user.uid,
          factory =
            viewModelFactory {
              initializer {
                val app =
                  checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                  }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                RoktosebaViewModel(
                  repository = FirestoreBloodDonationRepository(db = db, auth = auth),
                  currentUserId = user.uid,
                )
              }
            },
        )
      RoktosebaApp(viewModel = viewModel)
    }
  }
}

private data class NavTabItem(
  val tab: AppTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val navTabs =
  listOf(
    NavTabItem(
      tab = AppTab.EMERGENCY_FEED,
      label = "জরুরি রক্ত",
      selectedIcon = Icons.Filled.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_tab_home",
    ),
    NavTabItem(
      tab = AppTab.FIND_DONORS,
      label = "রক্তদাতা",
      selectedIcon = Icons.Filled.People,
      unselectedIcon = Icons.Outlined.People,
      testTag = "nav_tab_donors",
    ),
    NavTabItem(
      tab = AppTab.REQUEST_BLOOD,
      label = "রক্ত চান",
      selectedIcon = Icons.Filled.AddAlert,
      unselectedIcon = Icons.Outlined.AddAlert,
      testTag = "nav_tab_request",
    ),
    NavTabItem(
      tab = AppTab.MY_PROFILE,
      label = "প্রোফাইল",
      selectedIcon = Icons.Filled.Person,
      unselectedIcon = Icons.Outlined.Person,
      testTag = "nav_tab_profile",
    ),
  )

@Composable
fun RoktosebaApp(viewModel: RoktosebaViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val focusManager = LocalFocusManager.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  LaunchedEffect(uiState.streamError) {
    val err = uiState.streamError
    if (err != null) {
      snackbarHostState.showSnackbar(err)
    }
  }

  BackHandler(enabled = uiState.currentTab != AppTab.EMERGENCY_FEED) {
    focusManager.clearFocus()
    viewModel.selectTab(AppTab.EMERGENCY_FEED)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 700.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        RoktosebaHeaderBar(
          activeDonor = uiState.activeDonor,
          onBadgeClick = {
            focusManager.clearFocus()
            viewModel.selectTab(AppTab.MY_PROFILE)
          },
        )
      },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar(
            containerColor = Color.White,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            navTabs.forEach { item ->
              val selected = uiState.currentTab == item.tab
              NavigationBarItem(
                selected = selected,
                onClick = {
                  focusManager.clearFocus()
                  viewModel.selectTab(item.tab)
                },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = {
                  Text(
                    text = item.label,
                    maxLines = 1,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MedicalCrimson,
                    selectedTextColor = MedicalCrimson,
                    indicatorColor = MedicalRoseSoft,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted,
                  ),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(
            containerColor = Color.White,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(modifier = Modifier.weight(0.2f))
            navTabs.forEach { item ->
              val selected = uiState.currentTab == item.tab
              NavigationRailItem(
                selected = selected,
                onClick = {
                  focusManager.clearFocus()
                  viewModel.selectTab(item.tab)
                },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label, maxLines = 1) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MedicalCrimson,
                    selectedTextColor = MedicalCrimson,
                    indicatorColor = MedicalRoseSoft,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted,
                  ),
              )
            }
            Spacer(modifier = Modifier.weight(1f))
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          when (uiState.currentTab) {
            AppTab.EMERGENCY_FEED ->
              EmergencyFeedScreen(
                requests = uiState.filteredRequests,
                currentUserId = uiState.currentUserId,
                availableDonorsCount = uiState.allDonors.count { it.isAvailable },
                totalDonorsCount = uiState.allDonors.size,
                selectedBloodGroup = uiState.requestBloodGroupFilter,
                onSelectBloodGroup = viewModel::setRequestBloodGroupFilter,
                onNavigateToRequestBlood = {
                  focusManager.clearFocus()
                  viewModel.selectTab(AppTab.REQUEST_BLOOD)
                },
                onNavigateToFindDonors = { group ->
                  focusManager.clearFocus()
                  viewModel.setDonorBloodGroupFilter(group)
                  viewModel.selectTab(AppTab.FIND_DONORS)
                },
                onMarkRequestFulfilled = viewModel::markRequestFulfilled,
              )

            AppTab.FIND_DONORS ->
              FindDonorsScreen(
                donors = uiState.filteredDonors,
                searchQuery = uiState.donorSearchQuery,
                selectedBloodGroup = uiState.donorBloodGroupFilter,
                selectedArea = uiState.donorAreaFilter,
                availableOnly = uiState.donorAvailableOnly,
                onSearchQueryChange = viewModel::updateDonorSearchQuery,
                onSelectBloodGroup = viewModel::setDonorBloodGroupFilter,
                onSelectArea = viewModel::setDonorAreaFilter,
                onToggleAvailableOnly = viewModel::setDonorAvailableOnly,
                onResetFilters = viewModel::resetDonorFilters,
              )

            AppTab.REQUEST_BLOOD ->
              RequestBloodScreen(
                activeDonor = uiState.activeDonor,
                isSubmitting = uiState.isSubmitting,
                onSubmitRequest = viewModel::createBloodRequest,
              )

            AppTab.MY_PROFILE ->
              MyProfileScreen(
                activeDonor = uiState.activeDonor,
                newlyRegisteredDonor = uiState.newlyRegisteredDonor,
                isSubmitting = uiState.isSubmitting,
                profileError = uiState.profileError,
                onClearProfileError = viewModel::clearProfileError,
                onDismissNewBanner = viewModel::dismissNewlyRegisteredBanner,
                onRegisterDonor = viewModel::registerDonor,
                onSignOut = {
                  focusManager.clearFocus()
                  signOutUser(credentialManager = credentialManager, scope = scope)
                },
                onToggleAvailability = viewModel::toggleActiveDonorAvailability,
                onUpdateProfile = viewModel::updateActiveDonorProfile,
              )
          }
        }
      }
    }
  }
}

@Composable
private fun RoktosebaHeaderBar(
  activeDonor: DonorProfile?,
  onBadgeClick: () -> Unit,
) {
  Surface(color = Color.White, tonalElevation = 0.dp) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(MedicalCrimson),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Bloodtype,
              contentDescription = "রক্তসেবা মধুপুর লোগো",
              tint = Color.White,
              modifier = Modifier.size(24.dp),
            )
          }
          Column {
            Text(
              text = "রক্তসেবা মধুপুর",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = MedicalCrimsonDark,
            )
            Text(
              text = "Roktoseba Madhupur • ক্লাউড লাইভ",
              style = MaterialTheme.typography.labelSmall,
              color = InkMuted,
            )
          }
        }

        Surface(
          onClick = onBadgeClick,
          modifier = Modifier.heightIn(min = 48.dp).testTag("header_session_badge"),
          color = if (activeDonor != null) AvailableGreenSoft else MedicalRoseSoft,
          shape = RoundedCornerShape(999.dp),
          border =
            BorderStroke(
              1.dp,
              if (activeDonor != null) Color(0xFFA7F3D0) else MedicalBorderSoft,
            ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier.size(7.dp)
                  .clip(CircleShape)
                  .background(if (activeDonor != null) AvailableGreen else MedicalCrimson)
            )
            Text(
              text = activeDonor?.id ?: "প্রোফাইল তৈরি করুন",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = if (activeDonor != null) AvailableGreen else MedicalCrimsonDark,
            )
          }
        }
      }
      HorizontalDivider(color = MedicalDivider)
    }
  }
}
