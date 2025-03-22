package pt.isel.ls.webApi.model

import kotlinx.serialization.Serializable

@Serializable
data class CLUB(val cid : Int, val name: String, val owner: Int)