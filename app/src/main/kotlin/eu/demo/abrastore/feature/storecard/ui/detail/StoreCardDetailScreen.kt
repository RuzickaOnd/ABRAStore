package eu.demo.abrastore.feature.storecard.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.component.AppTopBar
import eu.demo.abrastore.core.designsystem.component.CenteredContent
import eu.demo.abrastore.core.designsystem.component.isWideWindow
import eu.demo.abrastore.core.designsystem.component.ErrorContent
import eu.demo.abrastore.core.designsystem.component.InfoRow
import eu.demo.abrastore.core.designsystem.component.LoadingContent
import eu.demo.abrastore.core.designsystem.component.SectionCard
import eu.demo.abrastore.core.designsystem.component.StoreImageGallery
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.LandscapePreview
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.core.ui.asString
import eu.demo.abrastore.core.ui.formatQuantity
import eu.demo.abrastore.core.ui.uiText
import eu.demo.abrastore.feature.storecard.domain.StoreCardDetail
import eu.demo.abrastore.feature.storecard.domain.StoreCardOverview
import eu.demo.abrastore.feature.storecard.ui.StoreCardPreviewData
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun StoreCardDetailRoute(
    storeCardId: String,
    onBack: () -> Unit,
    viewModel: StoreCardDetailViewModel = koinViewModel(key = storeCardId) { parametersOf(storeCardId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StoreCardDetailScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
fun StoreCardDetailScreen(
    state: StoreCardDetailUiState,
    onIntent: (StoreCardDetailIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = (state.content as? StoreCardDetailContent.Loaded)?.overview?.detail?.code
        ?: stringResource(R.string.storecard_detail_title)
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = title, onBack = onBack) },
    ) { padding ->
        CenteredContent(modifier = Modifier.padding(padding)) {
            when (val content = state.content) {
                StoreCardDetailContent.Loading -> LoadingContent()
                is StoreCardDetailContent.Error -> ErrorContent(
                    message = content.error.message.asString(),
                    isOffline = content.error.isOffline,
                    onRetry = { onIntent(StoreCardDetailIntent.Retry) },
                )
                is StoreCardDetailContent.Loaded -> StoreCardContent(content.overview)
            }
        }
    }
}

@Composable
private fun StoreCardContent(overview: StoreCardOverview) {
    val detail = overview.detail
    val wide = isWideWindow()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.spaceL),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceL),
    ) {
        Text(
            text = detail.name,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceL)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.spaceL)) {
                    BasicInfoSection(detail)
                    ImagesSection(overview)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.spaceL)) {
                    StockSection(detail)
                    UnitsSection(detail)
                }
            }
        } else {
            ImagesSection(overview)
            BasicInfoSection(detail)
            StockSection(detail)
            UnitsSection(detail)
        }
    }
}

@Composable
private fun ImagesSection(overview: StoreCardOverview) {
    SectionCard(title = stringResource(R.string.storecard_detail_images)) {
        if (overview.imagesLoaded) {
            StoreImageGallery(images = overview.images, articleName = overview.detail.name)
        } else {
            Text(
                text = stringResource(R.string.gallery_load_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun BasicInfoSection(detail: StoreCardDetail) {
    val none = stringResource(R.string.common_unknown)
    SectionCard(title = stringResource(R.string.storecard_detail_basic_info)) {
        InfoRow(label = stringResource(R.string.storecard_detail_code), value = detail.code.ifEmpty { none })
        detail.shortName?.let { InfoRow(label = stringResource(R.string.storecard_detail_short_name), value = it) }
        InfoRow(label = stringResource(R.string.storecard_detail_ean), value = detail.ean ?: none)
        InfoRow(label = stringResource(R.string.storecard_detail_unit), value = detail.mainUnit ?: none)
        detail.category?.let { InfoRow(label = stringResource(R.string.storecard_detail_category), value = it) }
        detail.vatRate?.let {
            InfoRow(label = stringResource(R.string.storecard_detail_vat), value = stringResource(R.string.storecard_detail_vat_value, formatQuantity(it)))
        }
        detail.specification?.let { InfoRow(label = stringResource(R.string.storecard_detail_specification), value = it) }
        detail.note?.let { InfoRow(label = stringResource(R.string.storecard_detail_note), value = it) }
    }
}

@Composable
private fun StockSection(detail: StoreCardDetail) {
    val unit = detail.mainUnit.orEmpty()
    SectionCard(title = stringResource(R.string.storecard_detail_stock)) {
        if (detail.stock.isEmpty()) {
            Text(stringResource(R.string.storecard_detail_stock_empty), style = MaterialTheme.typography.bodyMedium)
        } else {
            detail.stock.forEach { stock ->
                QuantityRow(
                    label = listOfNotNull(stock.storeCode, stock.storeName).joinToString(" – "),
                    value = "${formatQuantity(stock.quantity)} $unit".trim(),
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = Dimens.spaceS))
            QuantityRow(
                label = stringResource(R.string.storecard_detail_stock_total),
                value = "${formatQuantity(detail.totalQuantity)} $unit".trim(),
                bold = true,
            )
        }
    }
}

@Composable
private fun UnitsSection(detail: StoreCardDetail) {
    if (detail.units.isEmpty()) return
    SectionCard(title = stringResource(R.string.storecard_detail_units)) {
        detail.units.forEach { unit ->
            InfoRow(
                label = buildString {
                    append(unit.code)
                    append(" = ")
                    append(formatQuantity(unit.rate))
                    append(' ')
                    append(detail.mainUnit.orEmpty())
                    if (unit.isMain) append(" ★")
                },
                value = listOfNotNull(
                    unit.description,
                    unit.ean?.let { stringResource(R.string.storecard_ean_value, it) },
                ).joinToString("\n").ifEmpty { stringResource(R.string.common_unknown) },
            )
        }
    }
}

@Composable
private fun QuantityRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceXs)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else null,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else null,
        )
    }
}

@AppPreviews
@Composable
private fun StoreCardDetailScreenPreview() {
    PreviewWrapper {
        StoreCardDetailScreen(
            state = StoreCardDetailUiState(StoreCardDetailContent.Loaded(StoreCardPreviewData.overview)),
            onIntent = {},
            onBack = {},
        )
    }
}

@LandscapePreview
@Composable
private fun StoreCardDetailScreenLandscapePreview() {
    PreviewWrapper {
        StoreCardDetailScreen(
            state = StoreCardDetailUiState(StoreCardDetailContent.Loaded(StoreCardPreviewData.overview)),
            onIntent = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun StoreCardDetailScreenLoadingPreview() {
    PreviewWrapper {
        StoreCardDetailScreen(state = StoreCardDetailUiState(), onIntent = {}, onBack = {})
    }
}

@AppPreviews
@Composable
private fun StoreCardDetailScreenErrorPreview() {
    PreviewWrapper {
        StoreCardDetailScreen(
            state = StoreCardDetailUiState(
                StoreCardDetailContent.Error(ErrorUi(uiText(R.string.error_not_found), isOffline = false)),
            ),
            onIntent = {},
            onBack = {},
        )
    }
}
