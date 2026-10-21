package com.jeremy.imageclassification.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jeremy.imageclassification.ui.components.CameraPermissionState
import com.jeremy.imageclassification.ui.components.CameraPreview
import com.jeremy.imageclassification.ui.components.ModeSwitch
import com.jeremy.imageclassification.ui.components.PermissionScreen
import com.jeremy.imageclassification.ui.components.PhotoResult
import com.jeremy.imageclassification.ui.components.PredictionCard
import com.jeremy.imageclassification.ui.components.ShutterBar
import com.jeremy.imageclassification.ui.components.StatusChip
import com.jeremy.imageclassification.ui.util.ImageLoader
import com.jeremy.imageclassification.ui.viewmodel.ClassifierAction
import com.jeremy.imageclassification.ui.viewmodel.ClassifierEvent
import com.jeremy.imageclassification.ui.viewmodel.ClassifierMode
import com.jeremy.imageclassification.ui.viewmodel.ClassifierViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

@Composable
fun ClassifierScreen() {
    val viewModel: ClassifierViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var permissionRefresh by remember { mutableIntStateOf(0) }
    var requestAttempts by rememberSaveable { mutableIntStateOf(0) }
    var isPaused by rememberSaveable { mutableStateOf(false) }
    var captureRequest by remember { mutableIntStateOf(0) }
    var isDecodingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val isLive = uiState.mode == ClassifierMode.LIVE

    val onAction: (ClassifierAction) -> Unit = { action ->
        when (action) {
            is ClassifierAction.ClassifyFrame -> {
                if (isLive && !isPaused) viewModel.onAction(action)
            }

            is ClassifierAction.SelectPhoto -> {
                photoError = null
                viewModel.onAction(action)
            }

            is ClassifierAction.SetMode -> {
                isPaused = false
                photoError = null
                isDecodingPhoto = false
                viewModel.onAction(action)
            }

            else -> {
                viewModel.onAction(action)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ClassifierEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) permissionRefresh++
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasCameraPermission =
        remember(permissionRefresh) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED
        }
    val shouldShowRationale =
        remember(permissionRefresh) {
            activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true
        }
    val permissionState =
        when {
            hasCameraPermission -> {
                CameraPermissionState.GRANTED
            }

            requestAttempts == 0 -> {
                CameraPermissionState.NOT_YET_ASKED
            }

            requestAttempts > 1 && !shouldShowRationale -> {
                CameraPermissionState.PERMANENTLY_DENIED
            }

            else -> {
                CameraPermissionState.DENIED
            }
        }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) {
            permissionRefresh++
        }
    val galleryLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia(),
        ) { uri: Uri? ->
            if (uri != null) {
                photoError = null
                isDecodingPhoto = true
                coroutineScope.launch {
                    try {
                        val image =
                            withContext(Dispatchers.IO) {
                                ImageLoader.load(context.contentResolver, uri)
                            }
                        photoError = null
                        onAction(ClassifierAction.SelectPhoto(image.bitmap, image.rotationDegrees))
                    } catch (exception: Exception) {
                        photoError = exception.message ?: "Unable to load selected photo"
                    } finally {
                        isDecodingPhoto = false
                    }
                }
            }
        }

    val isCameraVisible = hasCameraPermission && (isLive || uiState.photo == null)

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color(0xFF090B0E)),
    ) {
        if (isCameraVisible) {
            CameraPreview(
                analysisEnabled = isLive,
                captureRequest = captureRequest,
                onAction = onAction,
            )
        }

        if (isCameraVisible && isLive) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.78f)
                        .aspectRatio(1f)
                        .border(
                            width = 1.5.dp,
                            color = Color.White.copy(alpha = 0.52f),
                            shape = RoundedCornerShape(28.dp),
                        ).semantics {
                            contentDescription =
                                "Viewfinder showing the square region used for classification"
                        },
            )
        }

        if (isCameraVisible && isLive) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(420.dp)
                        .background(
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        Color.Transparent,
                                        Color(0xE6090B0E),
                                        Color(0xF2090B0E),
                                    ),
                            ),
                        ),
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ModeSwitch(
                    mode = uiState.mode,
                    onAction = onAction,
                )
                uiState.inferenceMs?.let { StatusChip(inferenceMs = it) }
            }

            when {
                isLive && hasCameraPermission -> {
                    Spacer(Modifier.weight(1f))
                    PredictionCard(
                        isLoading = uiState.isLoading,
                        predictions = uiState.predictions,
                        error = uiState.error ?: photoError,
                        isPaused = isPaused,
                        onTogglePaused = { isPaused = !isPaused },
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                isLive -> {
                    PermissionScreen(
                        state = permissionState,
                        onRequestPermission = {
                            requestAttempts++
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onOpenSettings = {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null),
                                ),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                uiState.photo != null -> {
                    PhotoResult(
                        photo = uiState.photo!!,
                        isLoading = uiState.isLoading,
                        predictions = uiState.predictions,
                        error = uiState.error ?: photoError,
                        onAction = onAction,
                        onPickAnother = {
                            photoError = null
                            onAction(ClassifierAction.ClearPhoto)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                else -> {
                    if (hasCameraPermission) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        PermissionScreen(
                            state = permissionState,
                            onRequestPermission = {
                                requestAttempts++
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            onOpenSettings = {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null),
                                    ),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (isDecodingPhoto || photoError != null) {
                        PredictionCard(
                            isLoading = isDecodingPhoto,
                            predictions = emptyList(),
                            error = photoError,
                            isPaused = false,
                            onTogglePaused = {},
                            isPhotoMode = true,
                        )
                    }
                    ShutterBar(
                        onCapture = {
                            photoError = null
                            captureRequest++
                        },
                        onPickImage = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                                ),
                            )
                        },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                        captureEnabled = hasCameraPermission,
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
        )
    }
}
