package com.example.namma_shale.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object AssetList : Screen("asset_list")
    object AssetDetail : Screen("asset_detail/{assetId}") {
        fun createRoute(assetId: Int) = "asset_detail/$assetId"
    }
    object AddEditAsset : Screen("add_edit_asset?assetId={assetId}") {
        fun createRoute(assetId: Int? = null) = if (assetId != null) "add_edit_asset?assetId=$assetId" else "add_edit_asset"
    }
    object HealthCheckWizard : Screen("health_check_wizard")
    object IssueLog : Screen("issue_log")
    object RepairList : Screen("repair_list")
    object Report : Screen("report")
}
