package eu.demo.abrastore.feature.storecard.data.mapper

import eu.demo.abrastore.feature.storecard.data.remote.StoreCardDetailDto
import eu.demo.abrastore.feature.storecard.data.remote.StoreCardSummaryDto
import eu.demo.abrastore.feature.storecard.data.remote.StoreSubCardDto
import eu.demo.abrastore.feature.storecard.data.remote.StoreUnitDto
import eu.demo.abrastore.feature.storecard.domain.StoreCardDetail
import eu.demo.abrastore.feature.storecard.domain.StoreCardSummary
import eu.demo.abrastore.feature.storecard.domain.StoreStock
import eu.demo.abrastore.feature.storecard.domain.StoreUnit

fun StoreCardSummaryDto.toDomain(): StoreCardSummary = StoreCardSummary(
    id = id,
    code = code.orEmpty(),
    name = name.orEmpty(),
    ean = ean.orNullIfBlank(),
    unit = mainUnitCode.orNullIfBlank(),
)

fun StoreUnitDto.toDomain(): StoreUnit = StoreUnit(
    code = code.orEmpty(),
    ean = ean.orNullIfBlank(),
    rate = unitRate,
    description = description.orNullIfBlank(),
    isMain = isMain,
)

fun StoreSubCardDto.toDomain(): StoreStock = StoreStock(
    storeCode = storeCode.orNullIfBlank(),
    storeName = storeName.orNullIfBlank(),
    quantity = quantity,
)

fun StoreCardDetailDto.toDomain(units: List<StoreUnitDto>, stock: List<StoreSubCardDto>): StoreCardDetail = StoreCardDetail(
    id = id,
    code = code.orEmpty(),
    name = name.orEmpty(),
    shortName = shortName.orNullIfBlank(),
    ean = ean.orNullIfBlank(),
    mainUnit = mainUnitCode.orNullIfBlank(),
    category = categoryName.orNullIfBlank(),
    specification = specification.orNullIfBlank(),
    note = note.orNullIfBlank(),
    vatRate = vatRate,
    units = units.map { it.toDomain() },
    stock = stock.map { it.toDomain() },
)

private fun String?.orNullIfBlank(): String? = this?.takeIf { it.isNotBlank() }
