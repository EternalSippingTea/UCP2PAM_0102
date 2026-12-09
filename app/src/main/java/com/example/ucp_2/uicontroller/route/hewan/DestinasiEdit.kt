package com.example.ucp_2.uicontroller.route.hewan

import com.example.ucp_2.uicontroller.route.DestinasiNavigasi
import com.example.ucp_2.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit_hewan"
    override val titleRes = R.string.edit_hewan
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}