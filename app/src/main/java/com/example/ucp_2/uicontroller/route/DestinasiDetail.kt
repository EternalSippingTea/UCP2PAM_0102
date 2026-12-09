package com.example.ucp_2.uicontroller.route

import com.example.ucp_2.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.detail_hewan
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}