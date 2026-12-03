package eu.demo.abrastore.feature.receipt.ui.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.component.AppTopBar
import eu.demo.abrastore.core.designsystem.component.CenteredContent
import eu.demo.abrastore.core.designsystem.component.isWideWindow
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.LandscapePreview
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens

/**
 * Choice between receipt (příjem) and issue (výdej). Issue is intentionally a passive button (MVP scope).
 * Stateless screen without a ViewModel: it holds no state and only navigates.
 */
@Composable
fun ActivitySelectionScreen(
    onSelectReceipt: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.activity_title), onBack = onBack) },
    ) { padding ->
        CenteredContent(modifier = Modifier.padding(padding)) {
            val wide = isWideWindow()
            val receipt: @Composable (Modifier) -> Unit = {
                ActivityCard(
                    icon = Icons.Outlined.Inventory,
                    title = stringResource(R.string.activity_receipt_title),
                    description = stringResource(R.string.activity_receipt_description),
                    enabled = true,
                    onClick = onSelectReceipt,
                    modifier = it,
                )
            }
            val issue: @Composable (Modifier) -> Unit = {
                ActivityCard(
                    icon = Icons.Outlined.LocalShipping,
                    title = stringResource(R.string.activity_issue_title),
                    description = stringResource(R.string.activity_issue_description),
                    enabled = false,
                    onClick = {},
                    modifier = it,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.spaceL),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceL),
            ) {
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceL)) {
                        receipt(Modifier.weight(1f))
                        issue(Modifier.weight(1f))
                    }
                } else {
                    receipt(Modifier.fillMaxWidth())
                    issue(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ActivityCard(
    icon: ImageVector,
    title: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = Dimens.tileMinHeight)
            .semantics { if (!enabled) disabled() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.spaceXl),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(Dimens.iconL))
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@AppPreviews
@Composable
private fun ActivitySelectionScreenPreview() {
    PreviewWrapper { ActivitySelectionScreen(onSelectReceipt = {}, onBack = {}) }
}

@LandscapePreview
@Composable
private fun ActivitySelectionScreenLandscapePreview() {
    PreviewWrapper { ActivitySelectionScreen(onSelectReceipt = {}, onBack = {}) }
}
