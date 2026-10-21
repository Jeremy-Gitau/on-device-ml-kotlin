package com.jeremy.imageclassification.ui.components

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.jeremy.imageclassification.ui.viewmodel.ClassifierAction
import java.util.concurrent.Executors

@Composable
fun CameraPreview(
    analysisEnabled: Boolean,
    captureRequest: Int,
    onAction: (ClassifierAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnAction = rememberUpdatedState(onAction)
    val previewView =
        remember {
            PreviewView(context).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageCaptureState = remember { mutableStateOf<ImageCapture?>(null) }
    val lastCaptureRequest = remember { mutableStateOf(captureRequest) }

    AndroidView(
        factory = { previewView },
        modifier = modifier.fillMaxSize(),
    )

    DisposableEffect(cameraExecutor) {
        onDispose { cameraExecutor.shutdown() }
    }

    DisposableEffect(previewView, lifecycleOwner, analysisEnabled) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var cameraProvider: ProcessCameraProvider? = null
        var preview: Preview? = null
        var imageCapture: ImageCapture? = null
        var imageAnalysis: ImageAnalysis? = null
        var disposed = false

        cameraProviderFuture.addListener(
            {
                if (!disposed) {
                    cameraProvider = cameraProviderFuture.get()
                    val boundPreview =
                        Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                    val boundCapture = ImageCapture.Builder().build()
                    preview = boundPreview
                    imageCapture = boundCapture
                    imageCaptureState.value = boundCapture

                    val boundAnalysis =
                        if (analysisEnabled) {
                            ImageAnalysis
                                .Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                .build()
                                .also { analysis ->
                                    analysis.setAnalyzer(cameraExecutor) { image ->
                                        image.use {
                                            latestOnAction.value(
                                                ClassifierAction.ClassifyFrame(
                                                    it.toBitmap(),
                                                    it.imageInfo.rotationDegrees,
                                                ),
                                            )
                                        }
                                    }
                                }
                        } else {
                            null
                        }
                    imageAnalysis = boundAnalysis
                    val useCases =
                        buildList {
                            add(boundPreview)
                            add(boundCapture)
                            boundAnalysis?.let(::add)
                        }
                    cameraProvider?.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        *useCases.toTypedArray(),
                    )
                }
            },
            ContextCompat.getMainExecutor(context),
        )

        onDispose {
            disposed = true
            imageAnalysis?.clearAnalyzer()
            val useCases =
                buildList {
                    preview?.let(::add)
                    imageCapture?.let(::add)
                    imageAnalysis?.let(::add)
                }
            if (useCases.isNotEmpty()) cameraProvider?.unbind(*useCases.toTypedArray())
            if (imageCaptureState.value === imageCapture) imageCaptureState.value = null
        }
    }

    LaunchedEffect(captureRequest, imageCaptureState.value, analysisEnabled) {
        val imageCapture = imageCaptureState.value
        if (captureRequest > lastCaptureRequest.value && imageCapture != null) {
            lastCaptureRequest.value = captureRequest
            imageCapture.takePicture(
                cameraExecutor,
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        image.use {
                            latestOnAction.value(
                                ClassifierAction.SelectPhoto(
                                    it.toBitmap(),
                                    it.imageInfo.rotationDegrees,
                                ),
                            )
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        latestOnAction.value(
                            ClassifierAction.CaptureFailed(exception.message),
                        )
                    }
                },
            )
        }
    }
}
