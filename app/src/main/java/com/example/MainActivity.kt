package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notification.NotificationHelper
import com.example.notification.PostResult
import com.example.ui.NotificationDebuggerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.NotificationDebuggerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Register the three notification channels before any notification can be posted.
    NotificationHelper.createNotificationChannels(this)

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: NotificationDebuggerViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        var showRationaleDialog by remember { mutableStateOf(false) }
        var askedOnce by remember { mutableStateOf(false) }

        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val lifecycleOwner = LocalLifecycleOwner.current

        val permissionLauncher =
          rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            viewModel.updatePermission(granted)
            if (!granted) {
              showRationaleDialog = true
            } else {
              scope.launch { snackbarHostState.showSnackbar("Notification permission granted") }
            }
          }

        fun requestNotificationPermission() {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val shouldShowRationale =
              ActivityCompat.shouldShowRequestPermissionRationale(
                this@MainActivity,
                Manifest.permission.POST_NOTIFICATIONS,
              )
            if (shouldShowRationale) {
              showRationaleDialog = true
            } else {
              permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
          } else {
            viewModel.updatePermission(true)
          }
        }

        // Sync initial status and request POST_NOTIFICATIONS once on first launch (Android 13+).
        LaunchedEffect(Unit) {
          val granted = NotificationHelper.hasNotificationPermission(this@MainActivity)
          val count = NotificationHelper.getActiveNotificationCount(this@MainActivity)
          viewModel.updateSystemStatus(hasPermission = granted, activeCount = count)

          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !granted && !askedOnce) {
            askedOnce = true
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
          }
        }

        // Refresh permission and active notification count whenever returning to the app
        // without resetting the active Normal / God Mode page.
        DisposableEffect(lifecycleOwner) {
          val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
              viewModel.updateSystemStatus(
                hasPermission = NotificationHelper.hasNotificationPermission(this@MainActivity),
                activeCount = NotificationHelper.getActiveNotificationCount(this@MainActivity),
              )
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)
          onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        if (showRationaleDialog) {
          AlertDialog(
            onDismissRequest = { showRationaleDialog = false },
            title = { Text(stringResource(R.string.perm_rationale_title)) },
            text = { Text(stringResource(R.string.perm_rationale_body)) },
            confirmButton = {
              TextButton(
                onClick = {
                  showRationaleDialog = false
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val canPrompt =
                      ActivityCompat.shouldShowRequestPermissionRationale(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS,
                      )
                    if (canPrompt) {
                      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                      openAppNotificationSettings()
                    }
                  }
                }
              ) {
                Text(stringResource(R.string.perm_rationale_confirm))
              }
            },
            dismissButton = {
              TextButton(onClick = { showRationaleDialog = false }) {
                Text(stringResource(R.string.perm_rationale_dismiss))
              }
            },
          )
        }

        NotificationDebuggerScreen(
          uiState = uiState,
          snackbarHostState = snackbarHostState,
          onPageChanged = viewModel::setActivePage,
          onNormalTitleChange = viewModel::updateNormalTitle,
          onNormalMessageChange = viewModel::updateNormalMessage,
          onClearNormalText = viewModel::clearNormalInputs,
          onPostNormalNotification = {
            val normal = uiState.normalState
            when (
              val result =
                NotificationHelper.postQuickNotification(
                  context = this@MainActivity,
                  title = normal.title,
                  message = normal.message,
                  notificationId = normal.nextNotificationId,
                )
            ) {
              is PostResult.Success -> {
                viewModel.consumeNormalNotificationId()
                viewModel.updateActiveCount(
                  NotificationHelper.getActiveNotificationCount(this@MainActivity)
                )
                scope.launch {
                  snackbarHostState.showSnackbar("Sent notification #${result.id}")
                }
              }

              PostResult.PermissionDenied -> {
                viewModel.updatePermission(false)
                requestNotificationPermission()
              }

              is PostResult.Error -> {
                scope.launch { snackbarHostState.showSnackbar("Error: ${result.message}") }
              }
            }
          },
          onGodConfigChange = viewModel::updateGodConfig,
          onPostGodNotification = {
            when (
              val result =
                NotificationHelper.buildAndPostNotification(this@MainActivity, uiState.godConfig)
            ) {
              is PostResult.Success -> {
                viewModel.updateActiveCount(
                  NotificationHelper.getActiveNotificationCount(this@MainActivity)
                )
                scope.launch {
                  snackbarHostState.showSnackbar(
                    "Posted ID ${result.id} · ${result.styleLabel} on ${result.channelId}"
                  )
                }
              }

              PostResult.PermissionDenied -> {
                viewModel.updatePermission(false)
                requestNotificationPermission()
              }

              is PostResult.Error -> {
                scope.launch { snackbarHostState.showSnackbar("Error: ${result.message}") }
              }
            }
          },
          onRequestPermission = { requestNotificationPermission() },
          onOpenAppNotificationSettings = { openAppNotificationSettings() },
          onClearAll = {
            NotificationHelper.clearAllNotifications(this@MainActivity)
            viewModel.updateActiveCount(
              NotificationHelper.getActiveNotificationCount(this@MainActivity)
            )
            scope.launch { snackbarHostState.showSnackbar("Cleared all notifications") }
          },
          onResetGodDefaults = {
            viewModel.resetGodDefaults()
            scope.launch { snackbarHostState.showSnackbar("Reset God Mode to defaults") }
          },
        )
      }
    }
  }

  private fun openAppNotificationSettings() {
    val intent =
      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
      }
    startActivity(intent)
  }
}
