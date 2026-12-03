package eu.demo.abrastore.feature.storecard.ui.scanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.component.AppTopBar
import eu.demo.abrastore.core.designsystem.component.MessageContent
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.ui.asString
import eu.demo.abrastore.core.ui.uiText
import org.koin.androidx.compose.koinViewModel

enum class CameraPermissionState { Granted, NotRequested, Denied, PermanentlyDenied, NoCamera }

@Composable
fun ScannerRoute(
    onOpenDetail: (String) -> Unit,
    onOpenSearch: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ScannerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var permissionState by rememberSaveable { mutableStateOf(CameraPermissionState.NotRequested) }
    var askedOnce by rememberSaveable { mutableStateOf(false) }

    fun refreshPermission() {
        val hasCamera = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        permissionState = when {
            !hasCamera -> CameraPermissionState.NoCamera
            granted -> CameraPermissionState.Granted
            !askedOnce -> CameraPermissionState.NotRequested
            activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true -> CameraPermissionState.Denied
            else -> CameraPermissionState.PermanentlyDenied
        }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        askedOnce = true
        refreshPermission()
    }

    // Re-check when returning from system settings.
    LifecycleResumeEffect(Unit) {
        refreshPermission()
        onPauseOrDispose { }
    }
    LaunchedEffect(Unit) {
        refreshPermission()
        if (permissionState == CameraPermissionState.NotRequested) launcher.launch(Manifest.permission.CAMERA)
    }
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is ScannerEffect.OpenDetail -> onOpenDetail(effect.storeCardId)
                    is ScannerEffect.OpenSearch -> onOpenSearch(effect.query)
                }
            }
        }
    }

    ScannerScreen(
        state = state,
        permissionState = permissionState,
        onRequestPermission = { launcher.launch(Manifest.permission.CAMERA) },
        onOpenAppSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        },
        onBack = onBack,
        cameraContent = { modifier ->
            BarcodeCameraPreview(
                onBarcode = { viewModel.onIntent(ScannerIntent.BarcodeDetected(it)) },
                modifier = modifier,
            )
        },
    )
}

@Composable
fun ScannerScreen(
    state: ScannerUiState,
    permissionState: CameraPermissionState,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    cameraContent: @Composable (Modifier) -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.scanner_title), onBack = onBack) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (permissionState) {
                CameraPermissionState.Granted -> ScannerContent(state, cameraContent)
                CameraPermissionState.NotRequested, CameraPermissionState.Denied -> MessageContent(
                    icon = Icons.Outlined.PhotoCamera,
                    title = stringResource(R.string.scanner_permission_title),
                    message = stringResource(R.string.scanner_permission_rationale),
                    actionLabel = stringResource(R.string.scanner_permission_grant),
                    onAction = onRequestPermission,
                )
                CameraPermissionState.PermanentlyDenied -> MessageContent(
                    icon = Icons.Outlined.NoPhotography,
                    title = stringResource(R.string.scanner_permission_denied_title),
                    message = stringResource(R.string.scanner_permission_denied_message),
                    actionLabel = stringResource(R.string.scanner_open_settings),
                    onAction = onOpenAppSettings,
                )
                CameraPermissionState.NoCamera -> MessageContent(
                    icon = Icons.Outlined.NoPhotography,
                    title = stringResource(R.string.scanner_no_camera_title),
                    message = stringResource(R.string.scanner_no_camera_message),
                )
            }
        }
    }
}

@Composable
private fun ScannerContent(state: ScannerUiState, cameraContent: @Composable (Modifier) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        cameraContent(Modifier.fillMaxSize())
        // Aiming frame.
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = Dimens.contentMaxWidth / 2)
                .fillMaxWidth(0.8f)
                .aspectRatio(2f)
                .border(Dimens.spaceXs, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium),
        )
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(Dimens.spaceL)
                .widthIn(max = Dimens.formMaxWidth)
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Row(
                modifier = Modifier.padding(Dimens.spaceL),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceM),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.isLookingUp) {
                    CircularProgressIndicator(modifier = Modifier.size(Dimens.spaceXl))
                    Text(stringResource(R.string.scanner_looking_up, state.lastCode.orEmpty()))
                } else {
                    Text(
                        text = state.message?.asString() ?: stringResource(R.string.scanner_hint),
                        color = if (state.message != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@AppPreviews
@Composable
private fun ScannerScreenPreview() {
    PreviewWrapper {
        ScannerScreen(
            state = ScannerUiState(),
            permissionState = CameraPermissionState.Granted,
            onRequestPermission = {},
            onOpenAppSettings = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ScannerScreenNotFoundPreview() {
    PreviewWrapper {
        ScannerScreen(
            state = ScannerUiState(lastCode = "8590000000039", message = uiText(R.string.scanner_not_found, "8590000000039")),
            permissionState = CameraPermissionState.Granted,
            onRequestPermission = {},
            onOpenAppSettings = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ScannerScreenLookingUpPreview() {
    PreviewWrapper {
        ScannerScreen(
            state = ScannerUiState(isLookingUp = true, lastCode = "8590000000015"),
            permissionState = CameraPermissionState.Granted,
            onRequestPermission = {},
            onOpenAppSettings = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ScannerScreenRationalePreview() {
    PreviewWrapper {
        ScannerScreen(
            state = ScannerUiState(),
            permissionState = CameraPermissionState.Denied,
            onRequestPermission = {},
            onOpenAppSettings = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ScannerScreenPermanentlyDeniedPreview() {
    PreviewWrapper {
        ScannerScreen(
            state = ScannerUiState(),
            permissionState = CameraPermissionState.PermanentlyDenied,
            onRequestPermission = {},
            onOpenAppSettings = {},
            onBack = {},
        )
    }
}
