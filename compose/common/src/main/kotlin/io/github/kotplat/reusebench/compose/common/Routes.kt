package io.github.kotplat.reusebench.compose.common

import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data class CardDetailsRoute(val cardId: String)
@Serializable data object TransferRoute
@Serializable data object SettingsRoute
@Serializable data object ReceiptsRoute
