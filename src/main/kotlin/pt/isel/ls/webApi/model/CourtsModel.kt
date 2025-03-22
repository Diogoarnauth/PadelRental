package pt.isel.ls.webApi.model

import kotlinx.serialization.Serializable

@Serializable
data class COURT(val name: String, val cid: Int, val crid: Int)