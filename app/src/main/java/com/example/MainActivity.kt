package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.OmniPreferences
import com.example.data.OmniRepository
import com.example.data.PreferencesRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.LifeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.ToolboxScreen
import com.example.ui.theme.OmniTheme
import com.example.ui.viewmodel.OmniLifeViewModel
import com.example.ui.viewmodel.SettingsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val settingsViewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY])
            SettingsViewModel(PreferencesRepository(app.applicationContext))
          }
        },
      )
      val prefs by settingsViewModel.preferences.collectAsStateWithLifecycle()
      OmniTheme(themeMode = prefs.themeMode) {
        OmniRoot(prefs = prefs, settingsViewModel = settingsViewModel)
      }
    }
  }
}

private data class NavTab(
  val id: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val omniTabs = listOf(
  NavTab("today", R.string.nav_today, Icons.Rounded.Home, Icons.Outlined.Home),
  NavTab("life", R.string.nav_life, Icons.Rounded.Checklist, Icons.Outlined.Checklist),
  NavTab("tools", R.string.nav_toolbox, Icons.Rounded.Build, Icons.Outlined.Build),
  NavTab("more", R.string.nav_more, Icons.Rounded.Tune, Icons.Outlined.Tune),
)

@Composable
private fun OmniRoot(
  prefs: OmniPreferences,
  settingsViewModel: SettingsViewModel,
) {
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
  } else {
    key(user.uid) {
      OmniAuthenticatedShell(
        userId = user.uid,
        displayName = user.displayName.orEmpty(),
        email = user.email.orEmpty(),
        prefs = prefs,
        settingsViewModel = settingsViewModel,
      )
    }
  }
}

@Composable
private fun OmniAuthenticatedShell(
  userId: String,
  displayName: String,
  email: String,
  prefs: OmniPreferences,
  settingsViewModel: SettingsViewModel,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val lifeViewModel: OmniLifeViewModel = viewModel(
    key = userId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY])
        val dbId = app.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(dbId)
        OmniLifeViewModel(OmniRepository(db), userId)
      }
    },
  )

  val tasksState by lifeViewModel.tasks.collectAsStateWithLifecycle()
  val notesState by lifeViewModel.notes.collectAsStateWithLifecycle()
  val habitsState by lifeViewModel.habits.collectAsStateWithLifecycle()
  val transactionsState by lifeViewModel.transactions.collectAsStateWithLifecycle()
  val countdownsState by lifeViewModel.countdowns.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(lifeViewModel) {
    lifeViewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  var selectedNav by remember { mutableIntStateOf(0) }
  var selectedLifeTab by remember { mutableIntStateOf(0) }
  var activeToolId by remember { mutableStateOf<String?>(null) }

  if (selectedNav != 0 && !(selectedNav == 2 && activeToolId != null)) {
    BackHandler { selectedNav = 0 }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 700.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar {
            omniTabs.forEachIndexed { index, tab ->
              val label = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selectedNav == index,
                onClick = {
                  if (index == 2 && selectedNav == 2) activeToolId = null
                  selectedNav = index
                },
                icon = {
                  Icon(
                    imageVector = if (selectedNav == index) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_${tab.id}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail {
            omniTabs.forEachIndexed { index, tab ->
              val label = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selectedNav == index,
                onClick = {
                  if (index == 2 && selectedNav == 2) activeToolId = null
                  selectedNav = index
                },
                icon = {
                  Icon(
                    imageVector = if (selectedNav == index) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("rail_${tab.id}"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f)) {
          when (selectedNav) {
            0 -> TodayScreen(
              displayName = displayName,
              currencySymbol = prefs.currencySymbol,
              tasksState = tasksState,
              notesState = notesState,
              habitsState = habitsState,
              transactionsState = transactionsState,
              countdownsState = countdownsState,
              onOpenLifeTab = { tabIdx ->
                selectedLifeTab = tabIdx
                selectedNav = 1
              },
              onOpenTool = { toolId ->
                activeToolId = toolId
                selectedNav = 2
              },
              onToggleTask = lifeViewModel::toggleTask,
              onAddCountdown = lifeViewModel::addCountdown,
              onDeleteCountdown = lifeViewModel::deleteCountdown,
            )
            1 -> LifeScreen(
              selectedTab = selectedLifeTab,
              onSelectTab = { selectedLifeTab = it },
              currencySymbol = prefs.currencySymbol,
              tasksState = tasksState,
              notesState = notesState,
              habitsState = habitsState,
              transactionsState = transactionsState,
              onAddTask = lifeViewModel::addTask,
              onToggleTask = lifeViewModel::toggleTask,
              onDeleteTask = lifeViewModel::deleteTask,
              onSaveNote = lifeViewModel::saveNote,
              onToggleNotePin = lifeViewModel::toggleNotePin,
              onDeleteNote = lifeViewModel::deleteNote,
              onAddHabit = lifeViewModel::addHabit,
              onToggleHabitToday = lifeViewModel::toggleHabitToday,
              onDeleteHabit = lifeViewModel::deleteHabit,
              onAddTransaction = lifeViewModel::addTransaction,
              onDeleteTransaction = lifeViewModel::deleteTransaction,
            )
            2 -> ToolboxScreen(
              activeToolId = activeToolId,
              onSelectTool = { activeToolId = it },
              currencySymbol = prefs.currencySymbol,
              tallyCount = prefs.tallyCount,
              onTallyChange = settingsViewModel::updateTally,
            )
            else -> MoreScreen(
              displayName = displayName,
              email = email,
              themeMode = prefs.themeMode,
              currencySymbol = prefs.currencySymbol,
              onThemeChange = settingsViewModel::setThemeMode,
              onCurrencyChange = settingsViewModel::setCurrencySymbol,
              onSignOut = {
                signOutUser(credentialManager, scope)
              },
            )
          }
        }
      }
    }
  }
}
