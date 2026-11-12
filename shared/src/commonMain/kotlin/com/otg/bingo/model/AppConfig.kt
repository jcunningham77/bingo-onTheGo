package com.otg.bingo.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppConfig(
    @SerialName("show_tile_icons") val showTileIcons: Boolean = false,
    @SerialName("require_photo_to_complete_tile") val requirePhotoToCompleteTile: Boolean = false,
    @SerialName("ads_enabled") val adsEnabled: Boolean = false,
    @SerialName("banner_ads_enabled") val bannerAdsEnabled: Boolean = false,
    @SerialName("mrec_ads_enabled") val mrecAdsEnabled: Boolean = false,
    @SerialName("mrec_screens") val mrecScreens: List<String> = emptyList(),
    @SerialName("banner_ad_unit_id_android") val bannerAdUnitIdAndroid: String = "",
    @SerialName("banner_ad_unit_id_ios") val bannerAdUnitIdIos: String = "",
    @SerialName("mrec_ad_unit_id_android") val mrecAdUnitIdAndroid: String = "",
    @SerialName("mrec_ad_unit_id_ios") val mrecAdUnitIdIos: String = "",
)
